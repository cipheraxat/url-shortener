package com.cipheraxat.urlshortener.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class Base62Service {
    
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int BASE = ALPHABET.length();
    private static final int SHORT_CODE_LENGTH = 7;
    
    public String encode(long id) {
        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            sb.append(ALPHABET.charAt((int) (id % BASE)));
            id /= BASE;
        }
        
        // Pad the code to ensure consistent length
        while (sb.length() < SHORT_CODE_LENGTH) {
            sb.append(ALPHABET.charAt(ThreadLocalRandom.current().nextInt(BASE)));
        }
        
        return sb.toString();
    }
    
    public String generateRandomCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
            int index = ThreadLocalRandom.current().nextInt(BASE);
            sb.append(ALPHABET.charAt(index));
        }
        return sb.toString();
    }
}