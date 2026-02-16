package com.backend.urlshortener.ratelimiter;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

@Component
public class RateLimiter {

    private static final int LIMIT=100;
    private static final long WINDOW_MS=60_000; //1 min

    ConcurrentHashMap<String,RateLimitEntry> rateLimitMap=new ConcurrentHashMap<>();

    public boolean allowRequest(String key) {

        long now=System.currentTimeMillis();

        RateLimitEntry entry=rateLimitMap.computeIfAbsent(key, k->{
                RateLimitEntry e=new RateLimitEntry();
                e.windowStart=now;
                return e;
        });

        synchronized (entry) {

            if(now - entry.windowStart >= WINDOW_MS) { // check weather it is in the required time frame
                entry.windowStart=now;
                entry.count.reset();
            }

            if(entry.count.sum() >= LIMIT) {  // inside the time frame now check for the number of request made
                                              // w.r.t LIMIT
                return false;
            }


            entry.count.increment();

            return true;



        }

    }

}


// Just a data structure to store the info in one place i.e doing Encapsulation
class RateLimitEntry {
    LongAdder count=new LongAdder();
    volatile long windowStart;
}