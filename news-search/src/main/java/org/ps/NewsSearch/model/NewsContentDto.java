package org.ps.NewsSearch.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.springframework.hateoas.RepresentationModel;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NewsContentDto extends RepresentationModel<NewsContentDto>{
    @JsonAlias({"source"})
    private String source;

    @JsonAlias({"webUrl", "web_url"})
    private String url;

    @JsonAlias({"webTitle", "main"})
    private String title;

    @JsonAlias({"pages", "document_type"})
    private String type;

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public NewsContentDto(String source, String url, String title, String type) {
        this.source = source;
        this.url = url;
        this.title = title;
        this.type = type;
    }

    public NewsContentDto() {
    }

    @Override
    public String toString() {
        return "NewsContentDto{" +
                "source='" + source + '\'' +
                ", url='" + url + '\'' +
                ", title='" + title + '\'' +
                ", type='" + type + '\'' +
                '}';
    }

    @JsonProperty("headline")
    private void unpackHeadline(Map<String, Object> headline) {
        this.title = (String) headline.get("main");
    }
}
