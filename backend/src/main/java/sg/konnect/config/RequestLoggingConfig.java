package sg.konnect.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

@Slf4j
@Configuration
public class RequestLoggingConfig {

    @Bean
    public RequestLoggingFilter requestLoggingFilter() {
        return new RequestLoggingFilter();
    }

    public static class RequestLoggingFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain
        ) throws ServletException, IOException {
            
            // Skip logging for actuator endpoints
            if (request.getRequestURI().startsWith("/actuator")) {
                filterChain.doFilter(request, response);
                return;
            }

            Instant start = Instant.now();
            ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
            ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

            try {
                filterChain.doFilter(requestWrapper, responseWrapper);
            } finally {
                long duration = Duration.between(start, Instant.now()).toMillis();
                
                logRequest(requestWrapper, responseWrapper, duration);
                
                responseWrapper.copyBodyToResponse();
            }
        }

        private void logRequest(
                ContentCachingRequestWrapper request,
                ContentCachingResponseWrapper response,
                long duration
        ) {
            String method = request.getMethod();
            String uri = request.getRequestURI();
            int status = response.getStatus();
            String userAgent = request.getHeader("User-Agent");
            String remoteAddr = getClientIpAddress(request);

            if (status >= 500) {
                log.error("HTTP {} {} - Status: {} - Duration: {}ms - IP: {} - UA: {}",
                        method, uri, status, duration, remoteAddr, userAgent);
            } else if (status >= 400) {
                log.warn("HTTP {} {} - Status: {} - Duration: {}ms - IP: {} - UA: {}",
                        method, uri, status, duration, remoteAddr, userAgent);
            } else {
                log.info("HTTP {} {} - Status: {} - Duration: {}ms - IP: {}",
                        method, uri, status, duration, remoteAddr);
            }
        }

        private String getClientIpAddress(HttpServletRequest request) {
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
    }
}

