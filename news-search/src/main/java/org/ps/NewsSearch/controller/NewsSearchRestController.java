package org.ps.NewsSearch.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ps.NewsSearch.model.NewsContentDto;
import org.ps.NewsSearch.service.NewsSearchService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/news")
@Tag(name = "Search Latest News", description = "Perform News Search Operations On News Related articles")
class NewsSearchRestController {

    private final NewsSearchService newsSearchService;

    NewsSearchRestController(NewsSearchService newsSearchService) {
        this.newsSearchService = newsSearchService;
    }

    @GetMapping
    @Operation(summary = "Get news by search keyword", description = "Returns a list of news article", responses = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successful response",
                    content = @Content(
                            mediaType = "application/text",
                            examples = @ExampleObject(
                                    name = "News Example",
                                    value = """
                                            {
                                              "searchKeyword": "apple",
                                              "page": 1,
                                              "pageSize": 20,
                                              "totalPages": 2,
                                              "timeTakenMs": 5,
                                              "body": {
                                                "links": [
                                                  {
                                                    "rel": "prev",
                                                    "href": "/api/v1/news?q=&page=1"
                                                  },
                                                  {
                                                    "rel": "next",
                                                    "href": "/api/v1/news?q=&page=2"
                                                  }
                                                ],
                                                "content": [
                                                  {
                                                    "source": "Guardian",
                                                    "url": "https://www.theguardian.com/",
                                                    "title": "apple news",
                                                    "type": "article",
                                                    "links": [
                                                      {
                                                        "rel": "article",
                                                        "href": "https://www.theguardian.com/"
                                                      }
                                                    ]
                                                  }
                                                ]
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Something Went Wrong", content = @Content(
                    mediaType = "application/text",
                    examples = @ExampleObject(
                            name = "Error Example",
                            value = """
                                    {
                                       "status": "500",
                                       "message": "Something Went Wrong",
                                    }
                                    """)))
    })
    public ResponseEntity<?> search(
            @RequestParam String q,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "false") boolean offline
    ) throws Exception {
        long start = System.currentTimeMillis();
        Map<String, Object> result = newsSearchService.search(q, page, size, offline);
        long timeTaken = System.currentTimeMillis() - start;

        List<NewsContentDto> items = (List<NewsContentDto>) result.get("items");
        items.forEach(item -> {
            item.add(Link.of(item.getUrl()).withRel("article"));
        });

        int totalPages = (int) result.get("totalPages");
        int current = (int) result.get("currentPage");

        CollectionModel<NewsContentDto> body = CollectionModel.of(items);
        body.add(Link.of("/api/v1/news?q=" + q + "&page=" + Math.max(1, current - 1)).withRel("prev"));
        body.add(Link.of("/api/v1/news?q=" + q + "&page=" + Math.min(totalPages, current + 1)).withRel("next"));

        Map<String, Object> orderedResponse = new LinkedHashMap<>();
        orderedResponse.put("searchKeyword", q);
        orderedResponse.put("page", current);
        orderedResponse.put("pageSize", items.size());
        orderedResponse.put("totalPages", totalPages);
        orderedResponse.put("timeTakenMs", timeTaken);
        orderedResponse.put("body", body);


        return ResponseEntity.ok(orderedResponse);
    }
}
