package sg.konnect.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RateLimitingFilter Tests")
class RateLimitingFilterTest {

    private RateLimitingFilter rateLimitingFilter;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        rateLimitingFilter = new RateLimitingFilter();
    }

    @Test
    @DisplayName("Should allow request within rate limit")
    void doFilterInternal_WithinLimit_AllowsRequest() throws Exception {
        // Arrange
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getRequestURI()).thenReturn("/api/jobs");

        // Act
        rateLimitingFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);
        verify(response).setHeader(eq("X-RateLimit-Limit-Minute"), anyString());
        verify(response).setHeader(eq("X-RateLimit-Remaining-Minute"), anyString());
    }

    @Test
    @DisplayName("Should use X-Forwarded-For header when present")
    void getClientIp_WithXForwardedFor_UsesHeader() throws Exception {
        // Arrange
        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1, 10.0.0.1");
        when(request.getRequestURI()).thenReturn("/api/jobs");

        // Act
        rateLimitingFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should skip rate limiting for health check endpoints")
    void shouldNotFilter_HealthCheck_ReturnsTrue() throws Exception {
        // Arrange
        when(request.getRequestURI()).thenReturn("/actuator/health");

        // Act
        boolean result = rateLimitingFilter.shouldNotFilter(request);

        // Assert
        assert result;
    }

    @Test
    @DisplayName("Should skip rate limiting for Swagger endpoints")
    void shouldNotFilter_Swagger_ReturnsTrue() throws Exception {
        // Arrange
        when(request.getRequestURI()).thenReturn("/swagger-ui/index.html");

        // Act
        boolean result = rateLimitingFilter.shouldNotFilter(request);

        // Assert
        assert result;
    }

    @Test
    @DisplayName("Should apply rate limiting to API endpoints")
    void shouldNotFilter_ApiEndpoint_ReturnsFalse() throws Exception {
        // Arrange
        when(request.getRequestURI()).thenReturn("/api/jobs");

        // Act
        boolean result = rateLimitingFilter.shouldNotFilter(request);

        // Assert
        assert !result;
    }
}

