package com.samardash.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class MyService {

    private final RestClient restClient;

    public MyService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("https://samardash.com").build();
    }

    public String getDetails() {
        String html = this.restClient.get().retrieve().body(String.class);
        if (html == null || html.isBlank()) throw new IllegalStateException("The profile is unavailable.");
        var document = org.jsoup.Jsoup.parse(html);
        document.select("nav,footer,script,style").remove();
        return document.body().text();

    }

}
