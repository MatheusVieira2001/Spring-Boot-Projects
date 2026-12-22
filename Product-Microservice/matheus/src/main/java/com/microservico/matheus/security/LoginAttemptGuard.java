package com.microservico.matheus.security;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"admin", "internal"})
public class LoginAttemptGuard {
    private static final int MAX_FAILURES = 8;
    private static final long WINDOW_SECONDS = 15 * 60L;
    private final ConcurrentHashMap<String, Deque<Instant>> failures = new ConcurrentHashMap<>();

    public boolean isBlocked(String address) {
        Deque<Instant> attempts = failures.get(address);
        if (attempts == null) {
            return false;
        }
        synchronized (attempts) {
            removeExpired(attempts);
            return attempts.size() >= MAX_FAILURES;
        }
    }

    public void recordFailure(String address) {
        Deque<Instant> attempts = failures.computeIfAbsent(address, ignored -> new ArrayDeque<>());
        synchronized (attempts) {
            removeExpired(attempts);
            attempts.addLast(Instant.now());
        }
    }

    public void clear(String address) {
        failures.remove(address);
    }

    private void removeExpired(Deque<Instant> attempts) {
        Instant cutoff = Instant.now().minusSeconds(WINDOW_SECONDS);
        while (!attempts.isEmpty() && attempts.peekFirst().isBefore(cutoff)) {
            attempts.removeFirst();
        }
    }
}
