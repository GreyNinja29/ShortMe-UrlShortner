package com.backend.urlshortener.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UrlCreationRequestDTO {
    String originalUrl;
    String customName;
}
