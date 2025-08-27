package com.cipheraxat.urlshortener.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

@Component
public class UrlValidator {
    
    private static final Pattern URL_PATTERN = Pattern.compile(
            "^(https?|ftp)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]");
    
    public boolean isValidUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return false;
        }
        
        if (!URL_PATTERN.matcher(url).matches()) {
            return false;
        }
        
        try {
            new URI(url);
            return true;
        } catch (URISyntaxException e) {
            return false;
        }
    }
}