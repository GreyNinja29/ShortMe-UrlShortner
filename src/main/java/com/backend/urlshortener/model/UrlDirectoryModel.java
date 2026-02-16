package com.backend.urlshortener.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;


@Document(collection = "url-directory")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class UrlDirectoryModel {
    @Id
    private String id;

    @Indexed(unique = true)
    private String shortCode;

    private String originalUrl;

    private long accessCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


}
