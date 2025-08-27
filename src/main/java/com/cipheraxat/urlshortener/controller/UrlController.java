package com.cipheraxat.urlshortener.controller;

import com.cipheraxat.urlshortener.model.Url;
import com.cipheraxat.urlshortener.service.AnalyticsService;
import com.cipheraxat.urlshortener.service.UrlService;
import com.cipheraxat.urlshortener.util.UrlValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class UrlController {
    
    private final UrlService urlService;
    private final AnalyticsService analyticsService;
    private final UrlValidator urlValidator;
    
    @Value("${app.base.url}")
    private String baseUrl;
    
    @PostMapping("/shorten")
    public ResponseEntity<Map<String, Object>> shortenUrl(@RequestBody Map<String, String> request,
                                                         Principal principal) {
        String originalUrl = request.get("url");
        String customCode = request.get("customCode");
        String expirationStr = request.get("expiration");
        
        if (originalUrl == null || originalUrl.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "URL is required"));
        }
        
        if (!urlValidator.isValidUrl(originalUrl)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid URL format"));
        }
        
        String username = principal != null ? principal.getName() : "anonymous";
        
        Url url;
        
        try {
            if (customCode != null && !customCode.isEmpty()) {
                url = urlService.createShortUrlWithCustomCode(originalUrl, customCode, username);
            } else if (expirationStr != null && !expirationStr.isEmpty()) {
                LocalDateTime expirationDate = LocalDateTime.parse(expirationStr);
                url = urlService.createShortUrlWithExpiration(originalUrl, expirationDate, username);
            } else {
                url = urlService.createShortUrl(originalUrl, username);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("originalUrl", url.getOriginalUrl());
            response.put("shortCode", url.getShortCode());
            response.put("shortUrl", baseUrl + url.getShortCode());
            response.put("createdAt", url.getCreatedAt());
            response.put("expirationDate", url.getExpirationDate());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error shortening URL", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error processing request"));
        }
    }
    
    @GetMapping("/analytics/{shortCode}")
    public ResponseEntity<?> getAnalytics(@PathVariable String shortCode) {
        try {
            Map<String, Object> analytics = analyticsService.getAnalytics(shortCode);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            log.error("Error retrieving analytics", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}