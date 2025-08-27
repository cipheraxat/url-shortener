package com.cipheraxat.urlshortener.controller;

import com.cipheraxat.urlshortener.model.Url;
import com.cipheraxat.urlshortener.service.AnalyticsService;
import com.cipheraxat.urlshortener.service.UrlService;
import com.cipheraxat.urlshortener.util.UrlValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UrlControllerTest {
    
    @Mock
    private UrlService urlService;
    
    @Mock
    private AnalyticsService analyticsService;
    
    @Mock
    private UrlValidator urlValidator;
    
    @InjectMocks
    private UrlController urlController;
    
    private final String validUrl = "https://example.com";
    private final String shortCode = "abc123";
    private final String username = "testuser";
    
    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(urlController, "baseUrl", "http://localhost:8080/");
    }
    
    @Test
    public void testShortenUrl_Success() {
        // Arrange
        Map<String, String> request = new HashMap<>();
        request.put("url", validUrl);
        
        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn(username);
        
        Url url = new Url();
        url.setOriginalUrl(validUrl);
        url.setShortCode(shortCode);
        url.setCreatedAt(LocalDateTime.now());
        
        when(urlValidator.isValidUrl(validUrl)).thenReturn(true);
        when(urlService.createShortUrl(validUrl, username)).thenReturn(url);
        
        // Act
        ResponseEntity<Map<String, Object>> response = urlController.shortenUrl(request, principal);
        
        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().containsKey("shortUrl"));
        assertEquals("http://localhost:8080/" + shortCode, response.getBody().get("shortUrl"));
    }
    
    @Test
    public void testShortenUrl_EmptyUrl() {
        // Arrange
        Map<String, String> request = new HashMap<>();
        request.put("url", "");
        
        Principal principal = mock(Principal.class);
        
        // Act
        ResponseEntity<Map<String, Object>> response = urlController.shortenUrl(request, principal);
        
        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
    }
    
    @Test
    public void testShortenUrl_InvalidUrl() {
        // Arrange
        Map<String, String> request = new HashMap<>();
        request.put("url", "not-a-valid-url");
        
        Principal principal = mock(Principal.class);
        
        when(urlValidator.isValidUrl("not-a-valid-url")).thenReturn(false);
        
        // Act
        ResponseEntity<Map<String, Object>> response = urlController.shortenUrl(request, principal);
        
        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
    }
    
    @Test
    public void testShortenUrl_WithCustomCode() {
        // Arrange
        Map<String, String> request = new HashMap<>();
        request.put("url", validUrl);
        request.put("customCode", shortCode);
        
        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn(username);
        
        Url url = new Url();
        url.setOriginalUrl(validUrl);
        url.setShortCode(shortCode);
        url.setCreatedAt(LocalDateTime.now());
        url.setCustom(true);
        
        when(urlValidator.isValidUrl(validUrl)).thenReturn(true);
        when(urlService.createShortUrlWithCustomCode(validUrl, shortCode, username)).thenReturn(url);
        
        // Act
        ResponseEntity<Map<String, Object>> response = urlController.shortenUrl(request, principal);
        
        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().containsKey("shortUrl"));
        assertEquals("http://localhost:8080/" + shortCode, response.getBody().get("shortUrl"));
    }
    
    @Test
    public void testGetAnalytics_Success() {
        // Arrange
        Map<String, Object> analyticsData = new HashMap<>();
        analyticsData.put("totalClicks", 42);
        analyticsData.put("shortCode", shortCode);
        
        when(analyticsService.getAnalytics(shortCode)).thenReturn(analyticsData);
        
        // Act
        ResponseEntity<?> response = urlController.getAnalytics(shortCode);
        
        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals(42, responseBody.get("totalClicks"));
    }
    
    @Test
    public void testGetAnalytics_NotFound() {
        // Arrange
        when(analyticsService.getAnalytics(shortCode)).thenThrow(new RuntimeException("URL not found"));
        
        // Act
        ResponseEntity<?> response = urlController.getAnalytics(shortCode);
        
        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(((Map<String, Object>) response.getBody()).containsKey("error"));
    }
}