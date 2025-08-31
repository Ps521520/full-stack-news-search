package org.ps.NewsSearch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.ps.NewsSearch.exception.PageOutOfBoundException;
import org.ps.NewsSearch.model.NewsContentDto;
import org.ps.NewsSearch.model.NewsDto;
import org.ps.NewsSearch.service.provider.NewsProvider;
import org.ps.NewsSearch.util.Utils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class NewsSearchService {

    private final NewsProvider guardian;
    private final NewsProvider nyt;
    private final ObjectMapper objectMapper;

    private final Map<String, CachedEntry> cache = Collections.synchronizedMap(new LinkedHashMap<>());
    private static final long CACHE_TTL_5_Minutes = 5 * 60 * 1000;

    public NewsSearchService(@Qualifier("guardianProvider") NewsProvider guardian, @Qualifier("newYorkTimesProvider") NewsProvider nyt, ObjectMapper objectMapper) {
        this.guardian = guardian;
        this.nyt = nyt;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> search(String q, int page, int size, boolean offline) throws Exception {
        page = Math.max(1, page);
        String cacheKey = q + "|" + (page == 0 ? "" : page);
        List<NewsContentDto> aggregated;
        int total = 0;

        if (offline) {
            aggregated = loadOfflineSample(q);
            total = aggregated.size();
        } else {
            aggregated = new ArrayList<>();
            CachedEntry cached = cache.get(cacheKey);
            if (cached != null && !cached.isExpired()) {
                aggregated = cached.items;
                total = cached.total;
            } else {
                CompletableFuture<NewsDto> guardianNewsResponse = guardian.search(q, page);
                CompletableFuture<NewsDto> nytNewsResponse = nyt.search(q, page);

                if (guardianNewsResponse != null && guardianNewsResponse.get().getNewsContent() != null) {
                    aggregated.addAll(guardianNewsResponse.get().getNewsContent());
                    total += guardianNewsResponse.get().getTotal();
                }
                if (nytNewsResponse != null && nytNewsResponse.get().getNewsContent() != null) {
                    aggregated.addAll(nytNewsResponse.get().getNewsContent());
                    total += nytNewsResponse.get().getTotal();
                }

                if (aggregated.isEmpty()) {
                    aggregated = loadOfflineSample(q);
                    total = aggregated.size();
                } else {
                    cache.put(cacheKey, new CachedEntry(aggregated, System.currentTimeMillis() + CACHE_TTL_5_Minutes, total));
                }
            }
        }

        aggregated = Utils.dedupeByUrlAndTitle(aggregated);

        total = Math.max(aggregated.size(), total);
        int totalPages = Math.max(1, (int) Math.ceil((double) total / size));
        // just to show use of global exception handler
        if (page > totalPages) {
            throw new PageOutOfBoundException("Requested page is greater than total available page limit");
        }
        page = Math.min(Math.max(1, page), totalPages);
        List<NewsContentDto> pageItems = aggregated;

        Map<String, Object> res = new HashMap<>();
        res.put("items", pageItems);
        res.put("total", total);
        res.put("totalPages", totalPages);
        res.put("currentPage", page);
        res.put("pageSize", size);
        return res;
    }

    private List<NewsContentDto> loadOfflineSample(String q) throws IOException {
        InputStream inputStream = new ClassPathResource("data/data.json").getInputStream();
        NewsDto newsDto = objectMapper.readValue(inputStream, NewsDto.class);
        return newsDto.getNewsContent().stream().filter(item -> item.getUrl().contains(q) || item.getTitle().contains(q)).toList();
    }

    private static class CachedEntry {
        List<NewsContentDto> items;
        int total;
        long expiresAt;

        CachedEntry(List<NewsContentDto> items, long expiresAt, int total) {
            this.items = items;
            this.expiresAt = expiresAt;
            this.total = total;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }
}
