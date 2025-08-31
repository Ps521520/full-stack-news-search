package org.ps.NewsSearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.Arrays;

@SpringBootApplication
@EnableAsync
public class NewsSearchApplication {

    public static void main(String[] args) {
        SpringApplication.run(NewsSearchApplication.class, args);
    }
}
