package com.cipheraxat.urlshortener.controller;

import com.cipheraxat.urlshortener.model.Url;
import com.cipheraxat.urlshortener.service.AnalyticsService;
import com.cipheraxat.urlshortener.service.UrlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.view.RedirectView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Slf4j
public class RedirectController {
    
    private final UrlService urlService;
    private final AnalyticsService analyticsService;
    
    @GetMapping("/{shortCode}")
    public RedirectView redirectToOriginalUrl(@PathVariable String shortCode,
                                             HttpServletRequest request,
                                             HttpServletResponse response) {
        try {
            Optional<Url> urlOptional = urlService.getUrlByShortCode(shortCode);
            
            if (urlOptional.isPresent()) {
                Url url = urlOptional.get();
                
                // Record the click for analytics
                analyticsService.recordClick(shortCode, request);
                
                // Redirect to the original URL
                RedirectView redirectView = new RedirectView(url.getOriginalUrl());
                redirectView.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
                return redirectView;
            } else {
                // URL not found
                RedirectView redirectView = new RedirectView("/error/not-found");
                redirectView.setStatusCode(HttpStatus.NOT_FOUND);
                return redirectView;
            }
        } catch (Exception e) {
            log.error("Error redirecting", e);
            RedirectView redirectView = new RedirectView("/error/server-error");
            redirectView.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            return redirectView;
        }
    }
    
    @GetMapping("/error/not-found")
    public String notFound() {
        return "not-found";
    }
    
    @GetMapping("/error/server-error")
    public String serverError() {
        return "server-error";
    }
}