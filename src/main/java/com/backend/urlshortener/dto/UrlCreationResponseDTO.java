package com.backend.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UrlCreationResponseDTO {

    String id;
    String originalUrl;
    String shortCode;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;

}
