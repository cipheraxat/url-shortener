package com.cipheraxat.urlshortener.controller;

import com.cipheraxat.urlshortener.model.Url;
import com.cipheraxat.urlshortener.service.AnalyticsService;
import com.cipheraxat.urlshortener.service.UrlService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RedirectControllerTest {
    
    @Mock
    private UrlService urlService;
    
    @Mock
    private AnalyticsService analyticsService;
    
    @InjectMocks
    private RedirectController redirectController;
    
    private final String shortCode = "abc123";
    private final String originalUrl = "https://example.com";
    
    @Test
    public void testRedirectToOriginalUrl_Success() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        
        Url url = new Url();
        url.setShortCode(shortCode);
        url.setOriginalUrl(originalUrl);
        
        when(urlService.getUrlByShortCode(shortCode)).thenReturn(Optional.of(url));
        doNothing().when(analyticsService).recordClick(eq(shortCode), any());
        
        // Act
        RedirectView redirectView = redirectController.redirectToOriginalUrl(shortCode, request, response);
        
        // Assert
        assertEquals(originalUrl, redirectView.getUrl());
        assertEquals(HttpStatus.MOVED_PERMANENTLY, redirectView.getStatusCode());
    }
    
    @Test
    public void testRedirectToOriginalUrl_NotFound() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        
        when(urlService.getUrlByShortCode(shortCode)).thenReturn(Optional.empty());
        
        // Act
        RedirectView redirectView = redirectController.redirectToOriginalUrl(shortCode, request, response);
        
        // Assert
        assertEquals("/error/not-found", redirectView.getUrl());
        assertEquals(HttpStatus.NOT_FOUND, redirectView.getStatusCode());
    }
}