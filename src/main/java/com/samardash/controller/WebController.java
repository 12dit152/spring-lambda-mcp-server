package com.samardash.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
public class WebController {

    @GetMapping(value = {"/", "/index.html"}, produces = "text/html;charset=UTF-8")
    public String index() throws IOException {
        ClassPathResource resource = new ClassPathResource("static/index.html");
        return resource.getContentAsString(StandardCharsets.UTF_8);
    }
}