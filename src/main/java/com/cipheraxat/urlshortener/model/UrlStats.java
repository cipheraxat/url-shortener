package com.cipheraxat.urlshortener.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "url_stats")
public class UrlStats {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "url_id", nullable = false)
    private Url url;
    
    @Column(nullable = false)
    private LocalDateTime accessTime;
    
    private String ipAddress;
    
    private String userAgent;
    
    private String referrer;
    
    private String geoLocation;
    
    @PrePersist
    public void prePersist() {
        this.accessTime = LocalDateTime.now();
    }
}