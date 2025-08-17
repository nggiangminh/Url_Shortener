package com.project.url_shortener_be.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateUrlRequest {
    
    @NotBlank(message = "Original URL is required")
    @Pattern(regexp = "^(https?://)?[\\w\\d\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.]+$", 
             message = "Please provide a valid URL")
    private String originalUrl;
    
    private String customShortCode;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime expiresAt;
}