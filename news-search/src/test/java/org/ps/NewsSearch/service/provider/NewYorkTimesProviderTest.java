package org.ps.NewsSearch.service.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.ps.NewsSearch.model.NewsDto;
import org.ps.NewsSearch.util.Utils;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NewYorkTimesProviderTest {

    private static MockedStatic<Utils> utilsMock;

    private ObjectMapper objectMapper;
    private RestTemplate restTemplate;
    private NewYorkTimesProvider newYorkTimesProvider;

    @BeforeAll
    static void beforeAll() throws Exception {
        utilsMock = mockStatic(Utils.class);
        utilsMock.when(() -> Utils.decrypt(anyString(), anyString()))
                .thenReturn("decrypted-key");
    }

    @AfterAll
    static void afterAll() {
        utilsMock.close();
    }

    @BeforeEach
    void setUp() throws Exception {
        objectMapper = new ObjectMapper();
        restTemplate = mock(RestTemplate.class);
        newYorkTimesProvider = new NewYorkTimesProvider(objectMapper, "encrypted-key", "master-key", restTemplate, "base-url");
    }

    @Test
    void shouldReturnNewsDtoWhenApiResponseIsValid() throws Exception {
        String jsonResponse = """
                {
                  "response": {
                    "metadata": {
                      "hits": 123
                    },
                    "docs": [
                      {
                        "headline": { "main": "Test" },
                        "web_url": "https://example.com/article1"
                      }
                    ]
                  }
                }
                """;

        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(jsonResponse);

        CompletableFuture<NewsDto> result = newYorkTimesProvider.search("test", 1);

        assertThat(result).isNotNull();
        assertThat(result.get().getTotal()).isEqualTo(123);
        assertThat(result.get().getNewsContent()).hasSize(1);
        assertThat(result.get().getNewsContent().get(0).getTitle()).isEqualTo("Test");

        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        verify(restTemplate).getForObject(urlCaptor.capture(), eq(String.class));
        assertThat(urlCaptor.getValue())
                .contains("api-key=decrypted-key")
                .contains("q=test")
                .contains("page=0");
    }

    @Test
    void shouldLimitPageWhenPageExceedsAllowed() throws Exception {
        String jsonResponse = """
                {
                  "response": {
                    "metadata": {
                      "hits": 5
                    },
                    "docs": []
                  }
                }
                """;
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(jsonResponse);

        newYorkTimesProvider.search("query", 150);

        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        verify(restTemplate).getForObject(urlCaptor.capture(), eq(String.class));
        assertThat(urlCaptor.getValue()).contains("page=100");
    }

    @Test
    void shouldReturnNullWhenExceptionOccurs() throws Exception {
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenThrow(new RuntimeException("API error"));

        CompletableFuture<NewsDto> result = newYorkTimesProvider.search("errorTest", 1);

        assertThat(result).isNull();
    }
}
