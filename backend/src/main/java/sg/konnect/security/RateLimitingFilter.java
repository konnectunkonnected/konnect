package sg.konnect.security;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate limiting filter to prevent abuse and DDoS attacks.
 * Uses token bucket algorithm with configurable limits.
 */
@Component
@Slf4j
public class RateLimitingFilter extends OncePerRequestFilter {
    
    // Rate limiting configuration
    private static final int MAX_REQUESTS_PER_MINUTE = 100;
    private static final int MAX_REQUESTS_PER_HOUR = 1000;
    
    // Cache for tracking requests per IP address
    private final LoadingCache<String, AtomicInteger> requestCountsPerMinute;
    private final LoadingCache<String, AtomicInteger> requestCountsPerHour;
    
    public RateLimitingFilter() {
        super();
        
        // Initialize minute-level rate limiting cache
        requestCountsPerMinute = CacheBuilder.newBuilder()
                .expireAfterWrite(1, TimeUnit.MINUTES)
                .build(new CacheLoader<>() {
                    @Override
                    public AtomicInteger load(String key) {
                        return new AtomicInteger(0);
                    }
                });
        
        // Initialize hour-level rate limiting cache
        requestCountsPerHour = CacheBuilder.newBuilder()
                .expireAfterWrite(1, TimeUnit.HOURS)
                .build(new CacheLoader<>() {
                    @Override
                    public AtomicInteger load(String key) {
                        return new AtomicInteger(0);
                    }
                });
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {
        
        String clientIp = getClientIp(request);
        
        try {
            // Check minute-level rate limit
            int minuteCount = requestCountsPerMinute.get(clientIp).incrementAndGet();
            if (minuteCount > MAX_REQUESTS_PER_MINUTE) {
                log.warn("Rate limit exceeded for IP: {} (per minute)", clientIp);
                sendRateLimitError(response, "Too many requests. Please try again later.");
                return;
            }
            
            // Check hour-level rate limit
            int hourCount = requestCountsPerHour.get(clientIp).incrementAndGet();
            if (hourCount > MAX_REQUESTS_PER_HOUR) {
                log.warn("Rate limit exceeded for IP: {} (per hour)", clientIp);
                sendRateLimitError(response, "Hourly rate limit exceeded. Please try again later.");
                return;
            }
            
            // Add rate limit headers
            response.setHeader("X-RateLimit-Limit-Minute", String.valueOf(MAX_REQUESTS_PER_MINUTE));
            response.setHeader("X-RateLimit-Remaining-Minute", String.valueOf(MAX_REQUESTS_PER_MINUTE - minuteCount));
            response.setHeader("X-RateLimit-Limit-Hour", String.valueOf(MAX_REQUESTS_PER_HOUR));
            response.setHeader("X-RateLimit-Remaining-Hour", String.valueOf(MAX_REQUESTS_PER_HOUR - hourCount));
            
            filterChain.doFilter(request, response);
            
        } catch (ExecutionException e) {
            log.error("Error in rate limiting filter", e);
            filterChain.doFilter(request, response);
        }
    }
    
    /**
     * Get the client IP address from the request, considering proxy headers
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
    
    /**
     * Send a rate limit error response
     */
    private void sendRateLimitError(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        response.getWriter().write(String.format(
                "{\"error\": \"Rate Limit Exceeded\", \"message\": \"%s\", \"status\": %d}",
                message,
                HttpStatus.TOO_MANY_REQUESTS.value()
        ));
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Don't rate limit health check and actuator endpoints
        return path.startsWith("/actuator/") || 
               path.equals("/api-docs") || 
               path.startsWith("/swagger-ui");
    }
}

