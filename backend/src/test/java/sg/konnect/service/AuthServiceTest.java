package sg.konnect.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import sg.konnect.dto.auth.AuthResponse;
import sg.konnect.dto.auth.LoginRequest;
import sg.konnect.dto.auth.RegisterRequest;
import sg.konnect.entity.Role;
import sg.konnect.entity.Role.RoleName;
import sg.konnect.entity.User;
import sg.konnect.entity.User.UserType;
import sg.konnect.exception.BadRequestException;
import sg.konnect.exception.ResourceNotFoundException;
import sg.konnect.repository.RoleRepository;
import sg.konnect.repository.UserRepository;
import sg.konnect.security.JwtTokenProvider;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;
    private Role userRole;

    @BeforeEach
    void setUp() {
        // Setup register request
        registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setFirstName("Test");
        registerRequest.setLastName("User");
        registerRequest.setUserType("JOB_SEEKER");
        registerRequest.setPhone("+6591234567");
        registerRequest.setPreferredLanguage("en");

        // Setup login request
        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        // Setup user
        user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("test@example.com");
        user.setPasswordHash("encodedPassword");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setUserType(UserType.JOB_SEEKER);
        user.setActive(true);

        // Setup role
        userRole = new Role();
        userRole.setId(1L);
        userRole.setName(RoleName.ROLE_USER);
    }

    @Test
    void register_Success() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhone(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(roleRepository.findByName(RoleName.ROLE_USER)).thenReturn(Optional.of(userRole));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtTokenProvider.generateAccessToken(any(UUID.class))).thenReturn("accessToken");
        when(jwtTokenProvider.generateRefreshToken(any(UUID.class))).thenReturn("refreshToken");

        // Act
        AuthResponse response = authService.register(registerRequest);

        // Assert
        assertNotNull(response);
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("refreshToken", response.getRefreshToken());
        assertEquals(user.getId().toString(), response.getUserId());
        assertEquals(user.getEmail(), response.getEmail());
        assertEquals(user.getUserType().toString(), response.getUserType());

        verify(userRepository).existsByEmail("test@example.com");
        verify(userRepository).existsByPhone("+6591234567");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
        verify(jwtTokenProvider).generateAccessToken(any(UUID.class));
        verify(jwtTokenProvider).generateRefreshToken(any(UUID.class));
    }

    @Test
    void register_EmailAlreadyExists_ThrowsException() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> authService.register(registerRequest)
        );

        assertEquals("Email already registered", exception.getMessage());
        verify(userRepository).existsByEmail("test@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_PhoneAlreadyExists_ThrowsException() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhone(anyString())).thenReturn(true);

        // Act & Assert
        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> authService.register(registerRequest)
        );

        assertEquals("Phone number already registered", exception.getMessage());
        verify(userRepository).existsByPhone("+6591234567");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_Success() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateAccessToken(any(UUID.class))).thenReturn("accessToken");
        when(jwtTokenProvider.generateRefreshToken(any(UUID.class))).thenReturn("refreshToken");

        // Act
        AuthResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("refreshToken", response.getRefreshToken());
        assertEquals(user.getId().toString(), response.getUserId());
        assertEquals(user.getEmail(), response.getEmail());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByEmail("test@example.com");
        verify(userRepository).save(user); // For updating lastLoginAt
        verify(jwtTokenProvider).generateAccessToken(user.getId());
        verify(jwtTokenProvider).generateRefreshToken(user.getId());
    }

    @Test
    void login_InvalidCredentials_ThrowsException() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act & Assert
        assertThrows(
            BadCredentialsException.class,
            () -> authService.login(loginRequest)
        );

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void login_UserNotFound_ThrowsException() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> authService.login(loginRequest)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void refreshToken_Success() {
        // Arrange
        String refreshToken = "validRefreshToken";
        UUID userId = user.getId();
        
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateAccessToken(userId)).thenReturn("newAccessToken");
        when(jwtTokenProvider.generateRefreshToken(userId)).thenReturn("newRefreshToken");

        // Act
        AuthResponse response = authService.refreshToken(refreshToken);

        // Assert
        assertNotNull(response);
        assertEquals("newAccessToken", response.getAccessToken());
        assertEquals("newRefreshToken", response.getRefreshToken());
        assertEquals(userId.toString(), response.getUserId());

        verify(jwtTokenProvider).validateToken(refreshToken);
        verify(jwtTokenProvider).getUserIdFromToken(refreshToken);
        verify(userRepository).findById(userId);
    }

    @Test
    void refreshToken_InvalidToken_ThrowsException() {
        // Arrange
        String refreshToken = "invalidToken";
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(false);

        // Act & Assert
        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> authService.refreshToken(refreshToken)
        );

        assertEquals("Invalid refresh token", exception.getMessage());
        verify(jwtTokenProvider).validateToken(refreshToken);
        verify(jwtTokenProvider, never()).getUserIdFromToken(anyString());
    }

    @Test
    void refreshToken_UserNotFound_ThrowsException() {
        // Arrange
        String refreshToken = "validRefreshToken";
        UUID userId = UUID.randomUUID();
        
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> authService.refreshToken(refreshToken)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findById(userId);
    }
}

