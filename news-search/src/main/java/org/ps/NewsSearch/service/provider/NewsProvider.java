package org.ps.NewsSearch.service.provider;

import org.ps.NewsSearch.model.NewsDto;

import java.util.concurrent.CompletableFuture;

public interface NewsProvider {
    CompletableFuture<NewsDto> search(String q, int page) throws Exception;
}
