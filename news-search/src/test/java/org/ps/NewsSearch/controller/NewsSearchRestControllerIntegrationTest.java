package org.ps.NewsSearch.controller;

import org.junit.jupiter.api.Test;
import org.ps.NewsSearch.model.NewsContentDto;
import org.ps.NewsSearch.service.NewsSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = NewsSearchRestController.class)
class NewsSearchRestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NewsSearchService newsSearchService;

    @Test
    void whenSearchGetsCalledThenItShouldReturnExpectedJson() throws Exception {
        String q = "apple";
        int page = 2;

        NewsContentDto dto1 = new NewsContentDto("test1","https://example.com/article1","test1","test1");

        NewsContentDto dto2 = new NewsContentDto("test2","https://example.com/article2","test2","test2");

        List<NewsContentDto> items = Arrays.asList(dto1, dto2);

        Map<String, Object> serviceResult = new HashMap<>();
        serviceResult.put("items", items);
        serviceResult.put("totalPages", 5);
        serviceResult.put("currentPage", page);

        given(newsSearchService.search(eq(q), eq(page), eq(10), eq(false)))
                .willReturn(serviceResult);

        mockMvc.perform(get("/api/v1/news")
                        .param("q", q)
                        .param("page", String.valueOf(page))
                        .param("size", "10")
                        .param("offline", "false")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.searchKeyword", is(q)))
                .andExpect(jsonPath("$.page", is(page)))
                .andExpect(jsonPath("$.pageSize", is(items.size())))
                .andExpect(jsonPath("$.totalPages", is(5)))
                .andExpect(jsonPath("$.timeTakenMs", greaterThanOrEqualTo(0)))
                .andExpect(jsonPath("$.body.content", hasSize(2)))
                .andExpect(jsonPath("$.body.links[0].href", containsString("page=1")))
                .andExpect(jsonPath("$.body.links[1].href", containsString("page=3")))
                .andExpect(jsonPath("$.body.content[0].links[0].href",
                        is("https://example.com/article1")));
    }

    @Test
    void whenSearchGetsCalledThenItShouldReturnWithEmptyResults() throws Exception {
        String q = "nothing";

        Map<String, Object> serviceResult = new HashMap<>();
        serviceResult.put("items", Collections.emptyList());
        serviceResult.put("totalPages", 0);
        serviceResult.put("currentPage", 1);

        given(newsSearchService.search(eq(q), anyInt(), anyInt(), anyBoolean()))
                .willReturn(serviceResult);

        mockMvc.perform(get("/api/v1/news")
                        .param("q", q)
                        .param("page", "1")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.searchKeyword", is(q)))
                .andExpect(jsonPath("$.pageSize", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.body.content", empty()));
    }
}
