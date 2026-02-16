package com.backend.urlshortener.repo;

import com.backend.urlshortener.model.UrlDirectoryModel;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository


public interface UrlDirectoryRepo extends MongoRepository<UrlDirectoryModel,String> {

    public UrlDirectoryModel findByShortCode(String shortCode);
}
