package org.ps.NewsSearch.service.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ps.NewsSearch.exception.RateLimitException;
import org.ps.NewsSearch.model.NewsDto;
import org.ps.NewsSearch.util.Utils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.concurrent.CompletableFuture;

@Component("newYorkTimesProvider")
public class NewYorkTimesProvider implements NewsProvider {
    private final String apiKey;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    private final int TOTAL_ALLOWED_PAGES = 100;
    private final String masterKey;
    private final String baseUrl;

    public NewYorkTimesProvider(ObjectMapper objectMapper, @Value("${nyt.api.key}") String apiKey, @Value("${master.key}") String masterKey, RestTemplate restTemplate, @Value("${nyt.url}") String baseUrl) {
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.masterKey = masterKey;
        this.baseUrl = baseUrl;
    }

    @Override
    @Async
    public CompletableFuture<NewsDto> search(String q, int page) throws Exception {
        try {
            page = ((page - 1) > TOTAL_ALLOWED_PAGES) ? TOTAL_ALLOWED_PAGES : (page - 1);
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .queryParam("q", q)
                    .queryParam("page", page)
                    .queryParam("api-key", Utils.decrypt(apiKey, masterKey))
                    .toUriString();

            String json = restTemplate.getForObject(url, String.class);
            JsonNode response = objectMapper.readTree(json);
//            if(response.status == 429){
//                Thread.sleep(5000);
//                json = restTemplate.getForObject(url, String.class);
//                response = objectMapper.readTree(json);
////                throw new RateLimitException("Rate Limit Exceeded");
//            }
            NewsDto newsDto = objectMapper.treeToValue(response.get("response"), NewsDto.class);
            newsDto.setTotal(response.get("response").get("metadata").get("hits").asInt());
            return CompletableFuture.completedFuture(newsDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
