package com.redwood.example.ratelimiter;

import org.springframework.stereotype.Service;          // For @Service annotation
import jakarta.annotation.PostConstruct;
import com.fasterxml.jackson.databind.JsonNode;      // For JsonNode
import com.fasterxml.jackson.databind.ObjectMapper;  // For ObjectMapper
import org.springframework.core.io.ClassPathResource; // For ClassPathResource

import java.io.InputStream;                           
import java.util.Map;                                 
import java.util.HashMap;   

@Service
public class RateLimiterService {

    private TokenBucket globalBucket; //seperate bucket for "*", because we want this to be default for getOrDefault
    private final Map<String,TokenBucket> buckets = new HashMap<>();
    //Key of hashmap will be endpoint path, value will be TokenBucket instance
    private static final String CONFIG_PATH = "config.json";    

    @PostConstruct
    public void init(){
        try {
            InputStream inputStream = new ClassPathResource(CONFIG_PATH).getInputStream();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(inputStream);
            JsonNode limitsNode = rootNode.get("limits");
            //access limits array in config.json

            if (limitsNode.isArray()){
                for(JsonNode limit : limitsNode){
                    String endpoint = limit.get("endpoint").asText();
                    int refillRate = limit.get("refill-rate").asInt();
                    int bucketSize = limit.get("bucket-size").asInt();
                    
                    System.out.println("Creating rate limiter for " + endpoint);    
                    System.out.println(endpoint + " rate: " + refillRate + " bucket: " + bucketSize);
                    TokenBucket tokenBucket = new TokenBucket(bucketSize, refillRate); 
                    
                    if (endpoint.equals("*")) {
                        globalBucket = tokenBucket;
                    } else {
                        buckets.put(endpoint, tokenBucket);
                    }
                }

                if (globalBucket == null) {
                    throw new IllegalStateException("Global rate limit config (*) is required");
                }
            }
        }
        catch (Exception e){
            throw new RuntimeException("Failed to load rate limiter configuration", e);
        }
    }   

    //we use getOrDefault to return a global bucket if no specific bucket was found for path
    public boolean allowRequest(String path) {
        TokenBucket bucket = buckets.getOrDefault(path, globalBucket); 
        return bucket.consume();
    }

    public int getRemainingTokens(String path) {
        TokenBucket bucket = buckets.getOrDefault(path, globalBucket);
        return bucket.getAvailableTokens();
    }


}