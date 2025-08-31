package org.ps.NewsSearch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ps.NewsSearch.exception.PageOutOfBoundException;
import org.ps.NewsSearch.model.NewsContentDto;
import org.ps.NewsSearch.model.NewsDto;
import org.ps.NewsSearch.service.provider.GuardianProvider;
import org.ps.NewsSearch.service.provider.NewYorkTimesProvider;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NewsSearchServiceTest {

    private GuardianProvider guardian;
    private NewYorkTimesProvider nyt;
    private ObjectMapper objectMapper;
    private NewsSearchService service;

    @BeforeEach
    void setUp() {
        guardian = mock(GuardianProvider.class);
        nyt = mock(NewYorkTimesProvider.class);
        objectMapper = mock(ObjectMapper.class);
        service = new NewsSearchService(guardian, nyt, objectMapper);
    }

    @Test
    void whenSearchGetsCalledWithOfflineModeThenItShouldLoadsFromOfflineSample() throws Exception {
        NewsContentDto newsContentDto = new NewsContentDto("test1", "https://example.com/article1", "test1", "test1");

        NewsDto newsDto = new NewsDto(20, List.of(newsContentDto));

        InputStream mockStream = new ByteArrayInputStream("{}".getBytes());
        when(objectMapper.readValue(any(InputStream.class), eq(NewsDto.class)))
                .thenReturn(newsDto);

        Map<String, Object> result = service.search("test1", 1, 10, true);

        assertEquals(1, ((List<?>) result.get("items")).size());
        assertEquals(1, result.get("totalPages"));
        verify(guardian, never()).search(anyString(), anyInt());
        verify(nyt, never()).search(anyString(), anyInt());
    }

    @Test
    void whenSearchGetsCalledWithAndCacheHitThenItShouldReturnsCachedData() throws Exception {
        NewsContentDto newsContentDto = new NewsContentDto("test1", "https://example.com/article1", "test1", "test1");

        NewsDto newsDto = new NewsDto(20, List.of(newsContentDto));

        when(guardian.search(anyString(), anyInt())).thenReturn(CompletableFuture.completedFuture(newsDto));
        when(nyt.search(anyString(), anyInt())).thenReturn(null);

        service.search("test1", 1, 10, false);

        Map<String, Object> result = service.search("test1", 1, 10, false);

        assertEquals(1, ((List<?>) result.get("items")).size());
        verify(guardian, times(1)).search(anyString(), anyInt());
    }

    @Test
    void whenSearchGetsCalledWithAndCacheMissItShouldFetchesFromProviders() throws Exception {
        NewsContentDto newsContentDto1 = new NewsContentDto("test1", "https://example.com/article1", "Guardian News", "test1");
        NewsDto guardianNews = new NewsDto(1, List.of(newsContentDto1));

        NewsContentDto newsContentDto2 = new NewsContentDto("test1", "https://example.com/article1", "NYT News", "test1");
        NewsDto nytNews = new NewsDto(1, List.of(newsContentDto2));

        when(guardian.search(anyString(), anyInt())).thenReturn(CompletableFuture.completedFuture(guardianNews));
        when(nyt.search(anyString(), anyInt())).thenReturn(CompletableFuture.completedFuture(nytNews));

        Map<String, Object> result = service.search("news", 1, 10, false);

        List<?> items = (List<?>) result.get("items");
        assertEquals(2, items.size());
        assertEquals(2, result.get("total"));
        assertEquals(1, result.get("totalPages"));
        verify(guardian).search("news", 1);
        verify(nyt).search("news", 1);
    }

    @Test
    void whenSearchGetsCalledWithEmptyResultsThenFallsBackToOfflineSample() throws Exception {
        when(guardian.search(anyString(), anyInt())).thenReturn(null);
        when(nyt.search(anyString(), anyInt())).thenReturn(null);
        NewsContentDto newsContentDto = new NewsContentDto("test1", "https://example.com/article1", " Offline test1", "test1");
        NewsDto offlineNews = new NewsDto(1, List.of(newsContentDto));


        when(objectMapper.readValue(any(InputStream.class), eq(NewsDto.class)))
                .thenReturn(offlineNews);

        Map<String, Object> result = service.search("test1", 1, 10, false);

        assertEquals(1, ((List<?>) result.get("items")).size());
        assertTrue(((String) ((NewsContentDto) ((List<?>) result.get("items")).get(0)).getTitle())
                .contains("Offline"));
    }

    @Test
    void whenSearchGetsCalledWithPageOutOfBoundThenItShouldThrowsException() throws Exception {
        NewsContentDto newsContentDto = new NewsContentDto("test1", "https://example.com/article1", "test1", "test1");
        NewsDto newsDto = new NewsDto(1, List.of(newsContentDto));

        when(guardian.search(anyString(), anyInt())).thenReturn(CompletableFuture.completedFuture(newsDto));
        when(nyt.search(anyString(), anyInt())).thenReturn(null);

        assertThrows(PageOutOfBoundException.class, () -> {
            service.search("test1", 10, 10, false);
        });
    }

    @Test
    void whenSearchGetsCalledThenDeduplicationShouldGetApplied() throws Exception {
        NewsContentDto newsContentDto1 = new NewsContentDto("test1", "https://example.com/article1", "test1", "test1");
        NewsContentDto newsContentDto2 = new NewsContentDto("test1", "https://example.com/article1", "test1", "test1");
        NewsDto guardianNews = new NewsDto(2, List.of(newsContentDto1, newsContentDto2));

        when(guardian.search(anyString(), anyInt())).thenReturn(CompletableFuture.completedFuture(guardianNews));
        when(nyt.search(anyString(), anyInt())).thenReturn(null);

        Map<String, Object> result = service.search("test1", 1, 10, false);

        assertEquals(1, ((List<?>) result.get("items")).size());
    }
}
