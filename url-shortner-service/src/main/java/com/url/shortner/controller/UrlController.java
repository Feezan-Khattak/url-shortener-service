package com.url.shortner.controller;

import com.url.shortner.dtos.ShortenRequest;
import com.url.shortner.dtos.ShortenResponse;
import com.url.shortner.entities.UrlMapping;
import com.url.shortner.repositories.UrlMappingRepository;
import com.url.shortner.service.UrlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api")
public class UrlController {
   private final UrlService service;
   private final UrlMappingRepository repository;

   public UrlController(UrlService service, UrlMappingRepository repository) {
      this.service = service;
      this.repository = repository;
   }

   @PostMapping("/url/shorten")
   public ResponseEntity<ShortenResponse> shortenUrl(@RequestBody ShortenRequest request) {
      return ResponseEntity.ok(new ShortenResponse(
          service.shortenUrl(request.getLongUrl()
          )
      ));
   }

   @GetMapping("/{shortCode}")
   public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
      UrlMapping url = repository.findByShortCode(shortCode)
          .orElseThrow(() -> new RuntimeException("Not found"));

      return ResponseEntity.status(HttpStatus.FOUND)
          .location(URI.create(url.getLongUrl()))
          .build();
   }

}
