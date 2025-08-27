package com.cipheraxat.urlshortener.service;

import com.cipheraxat.urlshortener.model.Url;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UrlService {
    
    Url createShortUrl(String originalUrl, String createdBy);
    
    Url createShortUrlWithCustomCode(String originalUrl, String customCode, String createdBy);
    
    Url createShortUrlWithExpiration(String originalUrl, LocalDateTime expirationDate, String createdBy);
    
    Optional<Url> getUrlByShortCode(String shortCode);
    
    void deleteExpiredUrls();
}