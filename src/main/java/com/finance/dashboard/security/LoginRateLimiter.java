package com.finance.dashboard.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Limits login attempts per client IP (per rolling minute window).
 * First 3 logins allowed; 4th returns false so the controller can respond with 429.
 */
@Component
public class LoginRateLimiter {

    private static final int MAX_LOGINS_PER_WINDOW = 3;
    private static final long WINDOW_MS = 60_000L;

    private final Map<String, AtomicInteger> counts = new ConcurrentHashMap<>();
    private final Map<String, Long> windowStart = new ConcurrentHashMap<>();

    public synchronized boolean allowLogin(HttpServletRequest request) {
        String ip = normalizeIp(request.getRemoteAddr());
        long now = System.currentTimeMillis();
        windowStart.putIfAbsent(ip, now);
        if (now - windowStart.get(ip) > WINDOW_MS) {
            windowStart.put(ip, now);
            counts.put(ip, new AtomicInteger(0));
        }
        counts.putIfAbsent(ip, new AtomicInteger(0));
        int n = counts.get(ip).incrementAndGet();
        return n <= MAX_LOGINS_PER_WINDOW;
    }

    private static String normalizeIp(String ip) {
        if (ip == null || ip.isBlank()) {
            return "unknown";
        }
        if ("::1".equals(ip)
                || "0:0:0:0:0:0:0:1".equals(ip)
                || ip.startsWith("::1")
                || ip.contains("127.0.0.1")) {
            return "127.0.0.1";
        }
        return ip;
    }
}
