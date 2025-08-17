package com.project.url_shortener_be.controller;

import com.project.url_shortener_be.dto.UrlResponse;
import com.project.url_shortener_be.service.UrlService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@Slf4j
public class RedirectController {
    
    private final UrlService urlService;
    
    // Root redirect endpoint for short URLs (e.g., /abc123)
    @GetMapping("/{shortCode}")
    public void redirectFromRoot(@PathVariable String shortCode, HttpServletResponse response) {
        log.info("Redirecting from root path for short code: {}", shortCode);
        
        try {
            UrlResponse urlResponse = urlService.getUrlByShortCode(shortCode);
            
            // Increment click count
            urlService.incrementClickCount(shortCode);
            
            // Redirect to original URL
            response.sendRedirect(urlResponse.getOriginalUrl());
            
        } catch (IOException e) {
            log.error("Error redirecting from root: {}", e.getMessage());
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        } catch (Exception e) {
            log.error("Error getting URL for root redirect: {}", e.getMessage());
            response.setStatus(HttpStatus.NOT_FOUND.value());
        }
    }
}
