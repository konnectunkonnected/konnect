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

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityHeadersFilter Tests")
class SecurityHeadersFilterTest {

    private SecurityHeadersFilter securityHeadersFilter;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        securityHeadersFilter = new SecurityHeadersFilter();
    }

    @Test
    @DisplayName("Should set X-Content-Type-Options header")
    void doFilterInternal_SetsXContentTypeOptions() throws Exception {
        // Act
        securityHeadersFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader("X-Content-Type-Options", "nosniff");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should set X-Frame-Options header")
    void doFilterInternal_SetsXFrameOptions() throws Exception {
        // Act
        securityHeadersFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader("X-Frame-Options", "DENY");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should set X-XSS-Protection header")
    void doFilterInternal_SetsXXSSProtection() throws Exception {
        // Act
        securityHeadersFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader("X-XSS-Protection", "1; mode=block");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should set Content-Security-Policy header")
    void doFilterInternal_SetsContentSecurityPolicy() throws Exception {
        // Act
        securityHeadersFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader(eq("Content-Security-Policy"), anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should set Referrer-Policy header")
    void doFilterInternal_SetsReferrerPolicy() throws Exception {
        // Act
        securityHeadersFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should set Permissions-Policy header")
    void doFilterInternal_SetsPermissionsPolicy() throws Exception {
        // Act
        securityHeadersFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader(eq("Permissions-Policy"), anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should remove Server header")
    void doFilterInternal_RemovesServerHeader() throws Exception {
        // Act
        securityHeadersFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(response).setHeader("Server", "");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should set all security headers in single request")
    void doFilterInternal_SetsAllHeaders() throws Exception {
        // Act
        securityHeadersFilter.doFilterInternal(request, response, filterChain);

        // Assert - verify all headers are set
        verify(response, times(7)).setHeader(anyString(), anyString());
        verify(filterChain).doFilter(request, response);
    }
}

