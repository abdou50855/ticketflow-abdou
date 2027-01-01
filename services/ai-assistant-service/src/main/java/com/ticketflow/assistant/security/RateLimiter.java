package com.ticketflow.assistant.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiter {

    private final Map<String, Deque<Instant>> calls = new ConcurrentHashMap<>();
    private final int maxPerMinute;
    private final Clock clock;

    public RateLimiter(
            @Value("${ticketflow.assistant.requests-per-minute:10}") int maxPerMinute,
            Clock clock) {
        this.maxPerMinute = maxPerMinute;
        this.clock = clock;
    }

    public boolean tryAcquire(String subject) {
        Instant now = clock.instant();
        Instant cutoff = now.minusSeconds(60);
        Deque<Instant> window = calls.computeIfAbsent(subject, k -> new ArrayDeque<>());
        synchronized (window) {
            while (!window.isEmpty() && window.peekFirst().isBefore(cutoff)) {
                window.removeFirst();
            }
            if (window.size() >= maxPerMinute) {
                return false;
            }
            window.addLast(now);
            return true;
        }
    }
}
