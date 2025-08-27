package com.cipheraxat.urlshortener.repository;

import com.cipheraxat.urlshortener.model.Url;
import com.cipheraxat.urlshortener.model.UrlStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UrlStatsRepository extends JpaRepository<UrlStats, Long> {
    
    List<UrlStats> findByUrl(Url url);
    
    List<UrlStats> findByUrlAndAccessTimeBetween(Url url, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT COUNT(s) FROM UrlStats s WHERE s.url = ?1")
    Long countByUrl(Url url);
    
    @Query("SELECT s.geoLocation, COUNT(s) FROM UrlStats s WHERE s.url = ?1 GROUP BY s.geoLocation")
    List<Object[]> getGeoStats(Url url);
}