/*
 * (C) Copyright 2019-2025 Redwood Technology B.V., Houten, The Netherlands
 */

package com.redwood.example.ratelimiter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * This is a simple POJO (Plain Old Java Object) to represent our greeting data.
 * Spring Boot will automatically serialize this to JSON when returned from an endpoint.
 */
record Greeting(String message) {}

/**
 * POJO representing the reponse to a rate limit check.
 * 
 * @param message An message to be included in the response. This can be empty, but not {@code null}
 * @param allowed Whether or not the request should be allowed according to the rate limit check.
 * @param requestsRemaining The number of remaining requests like this that would be allowed.
 */
record LimitResponse(@NonNull String message, boolean allowed, int requestsRemaining) {}

// @RestController marks this class as a REST controller.
// It combines @Controller and @ResponseBody, meaning the return
// value of the methods will be directly bound to the web response body.
@RestController
@RequestMapping("/api")
public class ApiController {

    private final RateLimiterService rateLimiterService;

    public ApiController(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    /**
     * A basic hello world HTTP {@code GET} end point to check and make sure the API is 
     * up and running.
     * 
     * This accepts no parameter and returns a static message.
     * 
     * @return {@link Greeting} a POJO with some static text in it.
     */
    @GetMapping("/hello")
    public Greeting hello() {
        // This creates an object and Spring Boot converts it to JSON automatically.
        // The output will be: {"message": "Hello, World!"}
        return new Greeting("Hello, World!");
    }

    /**
     * Checks the remaining rate limit for the provided path and determines if the
     * request should be allowed. The appropriate {@link HttpStatus} is set as
     * as well.
     * 
     * @param path The path for which a rate limit check is needed.
     * 
     * @return {@link LimitResponse} POJO containing the results of the rate limit check.
     */
    @GetMapping("/check")
    public ResponseEntity<LimitResponse> check(@RequestParam String path) {
        boolean access = rateLimiterService.allowRequest(path);
        int remainingRequest = rateLimiterService.getRemainingTokens(path);

        LimitResponse response = new LimitResponse(
            access ? "Request allowed" : "Rate limit exceeded",
            access,
            remainingRequest
        );

        HttpStatus status = access ? HttpStatus.OK : HttpStatus.TOO_MANY_REQUESTS;
        return new ResponseEntity<>(response,status);
    }
}