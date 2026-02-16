package com.backend.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AnalyticsResponseDTO {

    private long totalUrlClicks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
