package com.redwood.example.ratelimiter;

public class TokenBucket {
    private final int bucketSize;
    private final int refillRate;
    private double currentTokens;
    private long lastTime;

    public TokenBucket(int bucketSize, int refillRate){
        this.bucketSize = bucketSize; // maximum number of tokens in the bucket
        this.refillRate = refillRate; // tokens added per second
        this.currentTokens = bucketSize; // start full
        this.lastTime= System.nanoTime(); // timestamp of last refill
    }

    /* 
    consumes a token from the bucket if available, returns true if successful, false otherwise
    */
    public synchronized boolean consume(){
        addToken(); // add token before trying to consume
        if (currentTokens >= 1){
            currentTokens--;
            return true;
        }
        return false;
    }

    public void addToken(){
        long nowTime = System.nanoTime();
        double tokensToAdd = ((nowTime - lastTime) / 1_000_000_000.0) * refillRate;
        
        if (tokensToAdd > 0){ 
            currentTokens = Math.min(bucketSize, currentTokens + tokensToAdd); // If adding token exceeds bucket size, cap it at bucket size.
            lastTime = nowTime; // update time
        }
    }

    public synchronized int getAvailableTokens(){
        addToken(); // add token before returning count
        return (int) Math.floor(currentTokens); //in case currentTokens is a decimal, we return the floored integer value
    }   
}