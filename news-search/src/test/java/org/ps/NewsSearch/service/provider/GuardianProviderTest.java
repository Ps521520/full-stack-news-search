package org.ps.NewsSearch.service.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.ps.NewsSearch.model.NewsContentDto;
import org.ps.NewsSearch.model.NewsDto;
import org.ps.NewsSearch.util.Utils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GuardianProviderTest {

    private static MockedStatic<Utils> utilsMock;

    private ObjectMapper objectMapper;
    private RestTemplate restTemplate;
    private GuardianProvider guardianProvider;

    private final String encryptedKey = "ENCRYPTED_KEY";
    private final String masterKey = "MASTER_KEY";
    private final String decryptedKey = "DECRYPTED_KEY";

    @BeforeEach
    void setUp() throws Exception {
        objectMapper = mock(ObjectMapper.class);
        restTemplate = mock(RestTemplate.class);

        utilsMock = mockStatic(Utils.class);
        utilsMock.when(() -> Utils.decrypt(anyString(), anyString()))
                .thenReturn(decryptedKey);

        guardianProvider = new GuardianProvider(objectMapper, encryptedKey, masterKey, restTemplate,"base-url");
    }

    @AfterEach
    void afterEach() throws Exception {
        utilsMock.close();
    }

    @Test
    void shouldReturnNewsDtoWhenApiCallSucceeds() throws Exception {
        String query = "test";
        int page = 1;
        String jsonResponse = "{ \"response\": { \"newsContent\": [] } }";

        JsonNode mockResponseNode = mock(JsonNode.class);
        NewsContentDto newsItem = new NewsContentDto("Guardian", "https://example.com/article1", "test1", "test1");
        NewsDto mockNewsDto = new NewsDto(1, List.of(newsItem));

        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenReturn(jsonResponse);
        when(objectMapper.readTree(jsonResponse)).thenReturn(mockResponseNode);
        when(mockResponseNode.get("response")).thenReturn(mockResponseNode);
        when(objectMapper.treeToValue(mockResponseNode, NewsDto.class)).thenReturn(mockNewsDto);

        CompletableFuture<NewsDto> result = guardianProvider.search(query, page);

        assertNotNull(result);
        assertEquals("Guardian", result.get().getNewsContent().get(0).getSource());
        verify(restTemplate).getForObject(contains("api-key=" + decryptedKey), eq(String.class));
    }

    @Test
    void shouldReturnNullWhenExceptionOccurs() throws Exception {
        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenThrow(new RuntimeException("API Error"));

        CompletableFuture<NewsDto> result = guardianProvider.search("any", 1);
        assertNull(result);
    }
}
