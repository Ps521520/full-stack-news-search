package org.ps.NewsSearch.service.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ps.NewsSearch.model.NewsDto;
import org.ps.NewsSearch.util.Utils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.concurrent.CompletableFuture;

@Component("guardianProvider")
public class GuardianProvider implements NewsProvider {

    private final String apiKey;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    private final String masterKey;
    private final String baseUrl;

    public GuardianProvider(ObjectMapper objectMapper, @Value("${guardian.api.key}") String apiKey, @Value("${master.key}") String masterKey, RestTemplate restTemplate, @Value("${guardian.url}") String baseUrl) {
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.masterKey = masterKey;
        this.baseUrl = baseUrl;
    }

    @Async
    @Override
    public CompletableFuture<NewsDto> search(String q, int page) throws Exception {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .queryParam("q", q)
                    .queryParam("page", page)
                    .queryParam("api-key", Utils.decrypt(apiKey, masterKey))
                    .toUriString();

            String json = restTemplate.getForObject(url, String.class);
            JsonNode response = objectMapper.readTree(json);
            NewsDto newsDto = objectMapper.treeToValue(response.get("response"), NewsDto.class);
            newsDto.getNewsContent().stream().forEach(content -> content.setSource("Guardian"));
            return CompletableFuture.completedFuture(newsDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
