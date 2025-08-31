package org.ps.NewsSearch.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NewsDto {
    @JsonAlias({"total", "hits"})
    private int total;

    @JsonAlias({"results", "docs"})
    private List<NewsContentDto> newsContent;

    public NewsDto() {}

    public NewsDto(int total, List<NewsContentDto> newsContent) {
        this.total = total;
        this.newsContent = newsContent;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<NewsContentDto> getNewsContent() {
        return newsContent;
    }

    public void setNewsContent(List<NewsContentDto> newsContent) {
        this.newsContent = newsContent;
    }
}
