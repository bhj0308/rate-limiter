package com.redwood.example.ratelimiter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RateLimiterServiceTest {

    private RateLimiterService service;

    @BeforeEach
    public void setup() {
        service = new RateLimiterService();
        service.init(); 
    }

    @Test
    public void testAllowV1Request() {
        //test api/v1/users path, with token bucket emptied after initialTokens requests
        String path = "/api/v1/users";
        int initialTokens = service.getRemainingTokens(path);
        for (int i = 0; i < initialTokens; i++) {
            assertTrue(service.allowRequest(path), "Request should be allowed");
        }

        assertFalse(service.allowRequest(path), "Request should be denied when tokens empty");
        assertEquals(0, service.getRemainingTokens(path), "No tokens should remain");
    }

    @Test
    public void testAllowV2Request() {
        //test api/v2/logs path, with token bucket emptied after initialTokens requests
        String path = "/api/v2/logs";

        int remaining = service.getRemainingTokens(path);
        int initialTokens = service.getRemainingTokens(path);
        for (int i = 0; i < initialTokens; i++) {
            assertTrue(service.allowRequest(path), "Request should be allowed");
        }

        assertFalse(service.allowRequest(path), "Request should be denied when tokens empty");
        assertEquals(0, service.getRemainingTokens(path), "No tokens should remain");
    }

    @Test
    public void testGlobalBucket() {
        // test global bucket by random url, with token bucket emptied after initialTokens requests
        String path = "/some/random/url";
        int initialTokens = service.getRemainingTokens(path);
        for (int i = 0; i < initialTokens; i++) {
            assertTrue(service.allowRequest(path), "Request should be allowed by global bucket");
        }

        assertFalse(service.allowRequest(path), "Request should be denied when global bucket tokens exhausted");
        assertEquals(0, service.getRemainingTokens(path), "No tokens should remain in global bucket");
    }


}
