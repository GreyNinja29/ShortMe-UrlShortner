package com.backend.urlshortener.controller;


import com.backend.urlshortener.dto.UrlCreationRequestDTO;
import com.backend.urlshortener.service.UrlService;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/ShortMe")
public class UserController {


    UrlService urlService;

    public UserController(UrlService urlService) {
        this.urlService=urlService;
    }



    @GetMapping("/greet")
    public String greet() {

        return "Initialization Log";
    }

    @Operation(summary = "Shorten a URL", description = "Takes a long URL and returns a shortened version")
    @PostMapping("/shorten")
    public ResponseEntity<?> shortenUrl(@RequestBody UrlCreationRequestDTO requestDTO) {

        return urlService.generateUrl(requestDTO);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirectByShortCode(@PathVariable String shortCode) {
        return urlService.redirect(shortCode);
    }

    @GetMapping("/{shortCode}/stats")
    public ResponseEntity<?> getStats(@PathVariable String shortCode) {
        return urlService.getAnalytics(shortCode);
    }



}
