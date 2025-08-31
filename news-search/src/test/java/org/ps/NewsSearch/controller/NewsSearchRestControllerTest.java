package org.ps.NewsSearch.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ps.NewsSearch.model.NewsContentDto;
import org.ps.NewsSearch.service.NewsSearchService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class NewsSearchRestControllerTest {

    private NewsSearchService newsSearchService;
    private NewsSearchRestController controller;

    @BeforeEach
    void setUp() {
        newsSearchService = mock(NewsSearchService.class);
        controller = new NewsSearchRestController(newsSearchService);
    }

    @Test
    void whenSearchGetsCalledThenItShouldReturnValidData() throws Exception {
        String q = "apple";
        int page = 2;
        int size = 10;

        NewsContentDto dto1 = new NewsContentDto("test1","https://example.com/article1","test1","test1");

        NewsContentDto dto2 = new NewsContentDto("test2","https://example.com/article2","test2","test2");

        List<NewsContentDto> items = Arrays.asList(dto1, dto2);

        Map<String, Object> serviceResult = new HashMap<>();
        serviceResult.put("items", items);
        serviceResult.put("totalPages", 5);
        serviceResult.put("currentPage", page);

        when(newsSearchService.search(eq(q), eq(page), eq(size), eq(false)))
                .thenReturn(serviceResult);

        ResponseEntity<?> response = controller.search(q, page, size, false);

        assertEquals(200, response.getStatusCodeValue());

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertNotNull(body);
        assertEquals(q, body.get("searchKeyword"));
        assertEquals(page, body.get("page"));
        assertEquals(items.size(), body.get("pageSize"));
        assertEquals(5, body.get("totalPages"));
        assertTrue((Long) body.get("timeTakenMs") >= 0);

        CollectionModel<?> collectionModel = (CollectionModel<?>) body.get("body");
        assertNotNull(collectionModel);

        assertTrue(collectionModel.hasLink("prev"));
        assertTrue(collectionModel.hasLink("next"));
        collectionModel.getContent().forEach(item -> {
            assertTrue(((NewsContentDto) item).hasLink("article"));
        });

        verify(newsSearchService, times(1))
                .search(eq(q), eq(page), eq(size), eq(false));
    }

    @Test
    void whenSearchGetsCalledThenFirstPagePrevLinkShouldPointToPage1() throws Exception {
        String q = "banana";
        int page = 1;

        NewsContentDto dto = new NewsContentDto("test1","https://example.com/banana1","test1","test1");

        List<NewsContentDto> items = Collections.singletonList(dto);

        Map<String, Object> serviceResult = new HashMap<>();
        serviceResult.put("items", items);
        serviceResult.put("totalPages", 3);
        serviceResult.put("currentPage", page);

        when(newsSearchService.search(eq(q), eq(page), anyInt(), anyBoolean()))
                .thenReturn(serviceResult);

        ResponseEntity<?> response = controller.search(q, page, 10, false);

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        CollectionModel<?> collectionModel = (CollectionModel<?>) body.get("body");
        Link prev = collectionModel.getLink("prev").orElseThrow();
        assertTrue(prev.getHref().contains("page=1"));
    }

    @Test
    void whenSearchGetsCalledThenPageNextLinkShouldPointToLastPage() throws Exception {
        String q = "mango";
        int page = 5;
        int totalPages = 5;

        NewsContentDto dto = new NewsContentDto("test1","https://example.com/mango1","test1","test1");

        Map<String, Object> serviceResult = new HashMap<>();
        serviceResult.put("items", Collections.singletonList(dto));
        serviceResult.put("totalPages", totalPages);
        serviceResult.put("currentPage", page);

        when(newsSearchService.search(eq(q), eq(page), anyInt(), anyBoolean()))
                .thenReturn(serviceResult);

        ResponseEntity<?> response = controller.search(q, page, 10, false);

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        CollectionModel<?> collectionModel = (CollectionModel<?>) body.get("body");
        Link next = collectionModel.getLink("next").orElseThrow();
        assertTrue(next.getHref().contains("page=" + totalPages));
    }

    @Test
    void whenSearchGetsCalledThenItShouldReturnEmptyResults() throws Exception {
        String q = "no results";
        Map<String, Object> serviceResult = new HashMap<>();
        serviceResult.put("items", Collections.emptyList());
        serviceResult.put("totalPages", 0);
        serviceResult.put("currentPage", 1);

        when(newsSearchService.search(eq(q), anyInt(), anyInt(), anyBoolean()))
                .thenReturn(serviceResult);

        ResponseEntity<?> response = controller.search(q, 1, 10, false);

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals(0, body.get("totalPages"));
        assertEquals(0, body.get("pageSize"));

        CollectionModel<?> collectionModel = (CollectionModel<?>) body.get("body");
        assertNotNull(collectionModel);
        assertTrue(collectionModel.getContent().isEmpty());
    }
}
