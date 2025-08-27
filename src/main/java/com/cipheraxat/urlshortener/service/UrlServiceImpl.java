package com.cipheraxat.urlshortener.service;

import com.cipheraxat.urlshortener.exception.UrlNotFoundException;
import com.cipheraxat.urlshortener.model.Url;
import com.cipheraxat.urlshortener.repository.UrlRepository;
import com.cipheraxat.urlshortener.util.UrlValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UrlServiceImpl implements UrlService {
    
    private final UrlRepository urlRepository;
    private final Base62Service base62Service;
    private final UrlValidator urlValidator;
    
    @Value("${app.base.url}")
    private String baseUrl;
    
    @Override
    public Url createShortUrl(String originalUrl, String createdBy) {
        if (!urlValidator.isValidUrl(originalUrl)) {
            throw new IllegalArgumentException("Invalid URL: " + originalUrl);
        }
        
        // Check if URL already exists for this user
        Optional<Url> existingUrl = urlRepository.findByOriginalUrlAndCreatedBy(originalUrl, createdBy);
        if (existingUrl.isPresent()) {
            return existingUrl.get();
        }
        
        // Create new URL
        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setCreatedBy(createdBy);
        
        // Save to get an ID
        url = urlRepository.save(url);
        
        // Generate short code using Base62 encoding
        String shortCode = generateUniqueShortCode(url.getId());
        url.setShortCode(shortCode);
        
        // Save again with the short code
        return urlRepository.save(url);
    }
    
    @Override
    public Url createShortUrlWithCustomCode(String originalUrl, String customCode, String createdBy) {
        if (!urlValidator.isValidUrl(originalUrl)) {
            throw new IllegalArgumentException("Invalid URL: " + originalUrl);
        }
        
        if (urlRepository.existsByShortCode(customCode)) {
            throw new IllegalArgumentException("Custom code already in use: " + customCode);
        }
        
        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(customCode);
        url.setCreatedBy(createdBy);
        url.setCustom(true);
        
        return urlRepository.save(url);
    }
    
    @Override
    public Url createShortUrlWithExpiration(String originalUrl, LocalDateTime expirationDate, String createdBy) {
        Url url = createShortUrl(originalUrl, createdBy);
        url.setExpirationDate(expirationDate);
        return urlRepository.save(url);
    }
    
    @Override
    @Cacheable(value = "urls", key = "#shortCode")
    public Optional<Url> getUrlByShortCode(String shortCode) {
        Optional<Url> url = urlRepository.findByShortCode(shortCode);
        
        if (url.isPresent() && url.get().getExpirationDate() != null && 
            url.get().getExpirationDate().isBefore(LocalDateTime.now())) {
            // URL has expired
            urlRepository.delete(url.get());
            return Optional.empty();
        }
        
        return url;
    }
    
    @Override
    @Scheduled(cron = "0 0 * * * *") // Run hourly
    @CacheEvict(value = "urls", allEntries = true)
    public void deleteExpiredUrls() {
        List<Url> expiredUrls = urlRepository.findByExpirationDateBefore(LocalDateTime.now());
        log.info("Deleting {} expired URLs", expiredUrls.size());
        urlRepository.deleteAll(expiredUrls);
    }
    
    private String generateUniqueShortCode(Long id) {
        String shortCode = base62Service.encode(id);
        
        // Check for collisions
        int attempts = 0;
        while (urlRepository.existsByShortCode(shortCode) && attempts < 5) {
            shortCode = base62Service.generateRandomCode();
            attempts++;
        }
        
        if (attempts >= 5) {
            throw new RuntimeException("Failed to generate unique short code after multiple attempts");
        }
        
        return shortCode;
    }
}