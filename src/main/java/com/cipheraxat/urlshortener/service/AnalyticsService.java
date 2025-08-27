package com.cipheraxat.urlshortener.service;

import com.cipheraxat.urlshortener.exception.UrlNotFoundException;
import com.cipheraxat.urlshortener.model.Url;
import com.cipheraxat.urlshortener.model.UrlStats;
import com.cipheraxat.urlshortener.repository.UrlRepository;
import com.cipheraxat.urlshortener.repository.UrlStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsService {
    
    private final UrlRepository urlRepository;
    private final UrlStatsRepository urlStatsRepository;
    
    public void recordClick(String shortCode, HttpServletRequest request) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL not found for short code: " + shortCode));
        
        UrlStats stats = UrlStats.builder()
                .url(url)
                .ipAddress(getClientIp(request))
                .userAgent(request.getHeader("User-Agent"))
                .referrer(request.getHeader("Referer"))
                .geoLocation(getGeoLocation(request))
                .build();
        
        urlStatsRepository.save(stats);
    }
    
    public Map<String, Object> getAnalytics(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL not found for short code: " + shortCode));
        
        List<UrlStats> stats = urlStatsRepository.findByUrl(url);
        
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("shortCode", url.getShortCode());
        analytics.put("originalUrl", url.getOriginalUrl());
        analytics.put("totalClicks", stats.size());
        analytics.put("createdAt", url.getCreatedAt());
        
        // Get clicks by day
        Map<String, Long> clicksByDay = stats.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getAccessTime().toLocalDate().toString(),
                        Collectors.counting()));
        analytics.put("clicksByDay", clicksByDay);
        
        // Get top browsers
        Map<String, Long> browsers = stats.stream()
                .collect(Collectors.groupingBy(
                        this::extractBrowser,
                        Collectors.counting()));
        analytics.put("browsers", browsers);
        
        // Get geographical distribution
        List<Object[]> geoStats = urlStatsRepository.getGeoStats(url);
        Map<String, Long> geoDistribution = new HashMap<>();
        for (Object[] stat : geoStats) {
            if (stat[0] != null) {
                geoDistribution.put((String) stat[0], (Long) stat[1]);
            }
        }
        analytics.put("geoDistribution", geoDistribution);
        
        return analytics;
    }
    
    private String getClientIp(HttpServletRequest request) {
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getHeader("Proxy-Client-IP");
        }
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getHeader("WL-Proxy-Client-IP");
        }
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getRemoteAddr();
        }
        return clientIp;
    }
    
    private String getGeoLocation(HttpServletRequest request) {
        // In a real implementation, this would use a GeoIP service
        // For demo purposes, we'll return a mock location
        return "Unknown";
    }
    
    private String extractBrowser(UrlStats stats) {
        String userAgent = stats.getUserAgent();
        if (userAgent == null) {
            return "Unknown";
        }
        
        if (userAgent.contains("Chrome")) {
            return "Chrome";
        } else if (userAgent.contains("Firefox")) {
            return "Firefox";
        } else if (userAgent.contains("Safari")) {
            return "Safari";
        } else if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
            return "Internet Explorer";
        } else if (userAgent.contains("Edge")) {
            return "Edge";
        } else {
            return "Other";
        }
    }
}