package com.cipheraxat.urlshortener.service;

import com.cipheraxat.urlshortener.model.Url;
import com.cipheraxat.urlshortener.repository.UrlRepository;
import com.cipheraxat.urlshortener.util.UrlValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UrlServiceTest {
    
    @Mock
    private UrlRepository urlRepository;
    
    @Mock
    private Base62Service base62Service;
    
    @Mock
    private UrlValidator urlValidator;
    
    @InjectMocks
    private UrlServiceImpl urlService;
    
    private final String validUrl = "https://example.com";
    private final String shortCode = "abc123";
    private final String username = "testuser";
    
    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(urlService, "baseUrl", "http://localhost:8080/");
    }
    
    @Test
    public void testCreateShortUrl_ValidUrl() {
        // Arrange
        Url savedUrl = new Url();
        savedUrl.setId(1L);
        savedUrl.setOriginalUrl(validUrl);
        savedUrl.setCreatedBy(username);
        
        Url finalUrl = new Url();
        finalUrl.setId(1L);
        finalUrl.setOriginalUrl(validUrl);
        finalUrl.setShortCode(shortCode);
        finalUrl.setCreatedBy(username);
        
        when(urlValidator.isValidUrl(validUrl)).thenReturn(true);
        when(urlRepository.findByOriginalUrlAndCreatedBy(validUrl, username)).thenReturn(Optional.empty());
        when(urlRepository.save(any(Url.class))).thenReturn(savedUrl).thenReturn(finalUrl);
        when(base62Service.encode(1L)).thenReturn(shortCode);
        
        // Act
        Url result = urlService.createShortUrl(validUrl, username);
        
        // Assert
        assertEquals(shortCode, result.getShortCode());
        assertEquals(validUrl, result.getOriginalUrl());
        assertEquals(username, result.getCreatedBy());
        
        verify(urlRepository, times(2)).save(any(Url.class));
    }
    
    @Test
    public void testCreateShortUrl_InvalidUrl() {
        // Arrange
        when(urlValidator.isValidUrl(validUrl)).thenReturn(false);
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            urlService.createShortUrl(validUrl, username);
        });
        
        verify(urlRepository, never()).save(any(Url.class));
    }
    
    @Test
    public void testCreateShortUrl_ExistingUrl() {
        // Arrange
        Url existingUrl = new Url();
        existingUrl.setId(1L);
        existingUrl.setOriginalUrl(validUrl);
        existingUrl.setShortCode(shortCode);
        existingUrl.setCreatedBy(username);
        
        when(urlValidator.isValidUrl(validUrl)).thenReturn(true);
        when(urlRepository.findByOriginalUrlAndCreatedBy(validUrl, username)).thenReturn(Optional.of(existingUrl));
        
        // Act
        Url result = urlService.createShortUrl(validUrl, username);
        
        // Assert
        assertEquals(shortCode, result.getShortCode());
        assertEquals(validUrl, result.getOriginalUrl());
        
        verify(urlRepository, never()).save(any(Url.class));
    }
    
    @Test
    public void testCreateShortUrlWithCustomCode_Success() {
        // Arrange
        Url url = new Url();
        url.setOriginalUrl(validUrl);
        url.setShortCode(shortCode);
        url.setCreatedBy(username);
        url.setCustom(true);
        
        when(urlValidator.isValidUrl(validUrl)).thenReturn(true);
        when(urlRepository.existsByShortCode(shortCode)).thenReturn(false);
        when(urlRepository.save(any(Url.class))).thenReturn(url);
        
        // Act
        Url result = urlService.createShortUrlWithCustomCode(validUrl, shortCode, username);
        
        // Assert
        assertEquals(shortCode, result.getShortCode());
        assertEquals(validUrl, result.getOriginalUrl());
        assertTrue(result.isCustom());
        
        verify(urlRepository).save(any(Url.class));
    }
    
    @Test
    public void testCreateShortUrlWithCustomCode_CodeAlreadyExists() {
        // Arrange
        when(urlValidator.isValidUrl(validUrl)).thenReturn(true);
        when(urlRepository.existsByShortCode(shortCode)).thenReturn(true);
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            urlService.createShortUrlWithCustomCode(validUrl, shortCode, username);
        });
        
        verify(urlRepository, never()).save(any(Url.class));
    }
    
    @Test
    public void testGetUrlByShortCode_Found() {
        // Arrange
        Url url = new Url();
        url.setOriginalUrl(validUrl);
        url.setShortCode(shortCode);
        
        when(urlRepository.findByShortCode(shortCode)).thenReturn(Optional.of(url));
        
        // Act
        Optional<Url> result = urlService.getUrlByShortCode(shortCode);
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals(validUrl, result.get().getOriginalUrl());
    }
    
    @Test
    public void testGetUrlByShortCode_NotFound() {
        // Arrange
        when(urlRepository.findByShortCode(shortCode)).thenReturn(Optional.empty());
        
        // Act
        Optional<Url> result = urlService.getUrlByShortCode(shortCode);
        
        // Assert
        assertFalse(result.isPresent());
    }
    
    @Test
    public void testGetUrlByShortCode_Expired() {
        // Arrange
        Url url = new Url();
        url.setOriginalUrl(validUrl);
        url.setShortCode(shortCode);
        url.setExpirationDate(LocalDateTime.now().minusDays(1)); // Already expired
        
        when(urlRepository.findByShortCode(shortCode)).thenReturn(Optional.of(url));
        
        // Act
        Optional<Url> result = urlService.getUrlByShortCode(shortCode);
        
        // Assert
        assertFalse(result.isPresent());
        verify(urlRepository).delete(url);
    }
    
    @Test
    public void testDeleteExpiredUrls() {
        // Arrange
        List<Url> expiredUrls = new ArrayList<>();
        expiredUrls.add(new Url());
        expiredUrls.add(new Url());
        
        when(urlRepository.findByExpirationDateBefore(any(LocalDateTime.class))).thenReturn(expiredUrls);
        
        // Act
        urlService.deleteExpiredUrls();
        
        // Assert
        verify(urlRepository).deleteAll(expiredUrls);
    }
}