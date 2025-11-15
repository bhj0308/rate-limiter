package com.redwood.example.ratelimiter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TokenBucketTest{

    @Test
    public void testConsumeAndAddToken() throws InterruptedException{
        int bucketSize = 5;
        int refillRate =1;
        TokenBucket bucket = new TokenBucket(bucketSize,refillRate);
        // 5 max size, +1 per second
        for (int i =0; i< bucketSize; i++)
        {
            assertTrue(bucket.consume(), "Token Consume availalbe");
        }

        assertFalse(bucket.consume(), "Token Consume not available");

        Thread.sleep(1000); // wait for 1 second

        assertTrue(bucket.consume(), "Token Consume available after refill");
    }

    @Test
    public void testAvailableTokens() throws InterruptedException {
        int bucketSize = 5;
        int refillRate =1;
        TokenBucket bucket = new TokenBucket(bucketSize, refillRate); 
        assertTrue(bucket.getAvailableTokens() == bucketSize, "Bucket should be full");
        Thread.sleep(1000);
        assertTrue(bucket.getAvailableTokens() == bucketSize, "Bucket should be full after waiting with no consumption");

        for (int i =0; i< 3; i++)
        {
            bucket.consume();
        }
        assertTrue(bucket.getAvailableTokens() == 2, "3 tokens consumed, 2 should remain");
        
        Thread.sleep(3000); // wait for 2 seconds to refill 2 tokens
        
        assertTrue(bucket.getAvailableTokens() == bucketSize, "2 tokens consumed, after 3 seconds wait, should be full again");
    }
}