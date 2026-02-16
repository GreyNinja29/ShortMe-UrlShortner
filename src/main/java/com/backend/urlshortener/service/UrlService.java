package com.backend.urlshortener.service;


import com.backend.urlshortener.dto.AnalyticsResponseDTO;
import com.backend.urlshortener.dto.UrlCreationRequestDTO;
import com.backend.urlshortener.dto.UrlCreationResponseDTO;
import com.backend.urlshortener.model.UrlDirectoryModel;
import com.backend.urlshortener.repo.UrlDirectoryRepo;
import com.backend.urlshortener.util.Base58;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

@Service
public class UrlService {

    @Autowired
    Base58 base58;

    @Autowired
    UrlDirectoryRepo urlRepo;

    @Autowired
    MongoTemplate mongoTemplate;


    @Autowired
    CacheManager cacheManager;


    // Using This Map Due to Concurrency Issue like race conditions
    // Also Using LongAdder for the same
  ConcurrentHashMap<String,LongAdder> accessCountMap=new ConcurrentHashMap<>();



   // Map<String,Long> map=new HashMap<>();


    public ResponseEntity<?> generateUrl(UrlCreationRequestDTO requestDTO) {
        String shortCode= base58.encode();


        UrlDirectoryModel urlModel= UrlDirectoryModel.builder()
                .originalUrl(requestDTO.getOriginalUrl())
                .accessCount(0)
                .shortCode(shortCode)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        urlRepo.save(urlModel);


        UrlCreationResponseDTO urlResponse=UrlCreationResponseDTO.builder()
                .id(urlModel.getId())
                .originalUrl(requestDTO.getOriginalUrl())
                .shortCode(shortCode)
                .createdAt(urlModel.getCreatedAt())
                .updatedAt(urlModel.getUpdatedAt())
                .build();



        return new ResponseEntity<>(urlResponse, HttpStatus.CREATED);




    }


    public ResponseEntity<?> redirect(String shortCode) {



        Cache redirectCache=cacheManager.getCache("REDIRECT_CACHE");

        if(redirectCache!=null) {
            String originalUrl=redirectCache.get(shortCode,String.class);

            if(originalUrl!=null) {


                accessCountMap.computeIfAbsent(shortCode,k->new LongAdder()).increment();

                return   ResponseEntity
                        .status(HttpStatus.FOUND)
                        .header(HttpHeaders.LOCATION,originalUrl)
                        .build();
            }
        }



        UrlDirectoryModel urlModel=urlRepo.findByShortCode(shortCode);
        if(urlModel==null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        String originalUrl= urlModel.getOriginalUrl();

        if(redirectCache!=null) {


            redirectCache.put(shortCode,originalUrl);
        }




//        urlModel.setAccessCount(urlModel.getAccessCount()+1);

        //map.put(urlModel.getId(),map.getOrDefault(urlModel.getId(),0L)+1);

        accessCountMap.computeIfAbsent(shortCode,k->new LongAdder()).increment();

        /// saving the expensive IO operation By doing Lazy Population in DB for access count
     //   urlRepo.save(urlModel);

        return   ResponseEntity
                .status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION,originalUrl)
                .build();


    }

    public ResponseEntity<?> getAnalytics(String shortCode) {

        UrlDirectoryModel urlModel=urlRepo.findByShortCode(shortCode);
        if(urlModel==null) {
            return new ResponseEntity<>("Url Not Found",HttpStatus.BAD_REQUEST);
        }



        AnalyticsResponseDTO statsResp= AnalyticsResponseDTO.builder()
                .totalUrlClicks(urlModel.getAccessCount())
                .createdAt(urlModel.getCreatedAt())
                .updatedAt(urlModel.getUpdatedAt())
                .build();


        return new ResponseEntity<>(statsResp,HttpStatus.OK);

    }


    ///  Lazy Population For AccessCount

    @Scheduled(fixedRate = 80_000)
    private void LazyPopulateAccessCount() {
        if(accessCountMap.isEmpty()) return;


        BulkOperations bulkOps=
                mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, UrlDirectoryModel.class);



        Map<String,LongAdder> snapshot=new HashMap<>(accessCountMap);
        accessCountMap.clear();

        for(Map.Entry<String,LongAdder> entry: snapshot.entrySet()) {
            Query query=new Query(Criteria.where("shortCode").is(entry.getKey()));
            Update update=new Update().inc("accessCount", entry.getValue().sum());

            bulkOps.updateOne(query,update);
        }

        bulkOps.execute(); //Bulk queries



    }
}
