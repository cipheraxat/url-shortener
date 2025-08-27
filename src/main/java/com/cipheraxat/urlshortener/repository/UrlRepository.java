package com.cipheraxat.urlshortener.repository;

import com.cipheraxat.urlshortener.model.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {
    
    Optional<Url> findByShortCode(String shortCode);
    
    boolean existsByShortCode(String shortCode);
    
    List<Url> findByExpirationDateBefore(LocalDateTime dateTime);
    
    Optional<Url> findByOriginalUrlAndCreatedBy(String originalUrl, String createdBy);
}