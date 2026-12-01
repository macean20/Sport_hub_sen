package com.Sporthub.Sporthub_Backend.Config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimitFilter extends OncePerRequestFilter {

    // 5 tentatives de login par minute par IP
    private static final int LOGIN_CAPACITY = 5;
    // 10 requêtes de paiement par minute par IP
    private static final int PAIEMENT_CAPACITY = 10;

    private final Map<String, Bucket> loginBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> paiementBuckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String ip = resolveClientIp(request);

        Bucket bucket = null;

        if ("/api/auth/login".equals(path)) {
            bucket = loginBuckets.computeIfAbsent(ip,
                    k -> buildBucket(LOGIN_CAPACITY, Duration.ofMinutes(1)));

        } else if (path.startsWith("/api/paiements")) {
            bucket = paiementBuckets.computeIfAbsent(ip,
                    k -> buildBucket(PAIEMENT_CAPACITY, Duration.ofMinutes(1)));
        }

        if (bucket != null && !bucket.tryConsume(1)) {
            rejectRequest(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private Bucket buildBucket(int capacity, Duration period) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(capacity, Refill.intervally(capacity, period)))
                .build();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void rejectRequest(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"success\":false,\"status\":\"TOO_MANY_REQUESTS\"," +
                "\"message\":\"Trop de requêtes. Réessayez dans quelques instants.\"," +
                "\"data\":null,\"timestamp\":\"" + LocalDateTime.now() + "\"}"
        );
    }
}
