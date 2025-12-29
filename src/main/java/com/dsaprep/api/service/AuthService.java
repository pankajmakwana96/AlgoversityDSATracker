package com.dsaprep.api.service;

import com.dsaprep.api.dto.request.LoginRequest;
import com.dsaprep.api.dto.request.RegisterRequest;
import com.dsaprep.api.dto.response.AuthResponse;
import com.dsaprep.api.dto.response.UserResponse;
import com.dsaprep.api.entity.AuthProvider;
import com.dsaprep.api.entity.RefreshToken;
import com.dsaprep.api.entity.User;
import com.dsaprep.api.entity.UserRole;
import com.dsaprep.api.exception.BadRequestException;
import com.dsaprep.api.exception.DuplicateResourceException;
import com.dsaprep.api.exception.UnauthorizedException;
import com.dsaprep.api.repository.UserRepository;
import com.dsaprep.api.security.JwtTokenProvider;
import com.dsaprep.api.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for authentication operations (register, login, refresh)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.access-token-expiration}")
    private Long accessTokenExpiration;

    /**
     * Register a new user with email and password
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        // Create new user
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .provider(AuthProvider.LOCAL)
                .role(UserRole.USER)
                .emailVerified(false) // Would be true after email verification
                .active(true)
                .currentStreak(0)
                .longestStreak(0)
                .build();

        user = userRepository.save(user);
        log.info("Registered new user: {}", user.getEmail());

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(),
                UserPrincipal.create(user).getAuthorities()
        );

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user, null);

        // Convert user to response DTO
        UserResponse userResponse = userService.toUserResponse(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(accessTokenExpiration)
                .user(userResponse)
                .build();
    }

    /**
     * Login with email and password
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user details
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            User user = userService.findById(userPrincipal.getId());

            // Check if account is active
            if (!user.getActive()) {
                throw new UnauthorizedException("Account has been deactivated");
            }

            // Update last login
            userService.updateLastLogin(user.getId());

            // Generate tokens
            String accessToken = jwtTokenProvider.generateAccessToken(authentication);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user, null);

            // Convert user to response DTO
            UserResponse userResponse = userService.toUserResponse(user);

            log.info("User logged in successfully: {}", user.getEmail());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .tokenType("Bearer")
                    .expiresIn(accessTokenExpiration)
                    .user(userResponse)
                    .build();

        } catch (BadCredentialsException e) {
            log.warn("Failed login attempt for email: {}", request.getEmail());
            throw new UnauthorizedException("Invalid email or password");
        }
    }

    /**
     * Refresh access token using refresh token
     */
    @Transactional
    public AuthResponse refreshAccessToken(String refreshTokenStr) {
        // Verify refresh token
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(refreshTokenStr);

        User user = refreshToken.getUser();

        // Generate new access token
        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(),
                UserPrincipal.create(user).getAuthorities()
        );

        log.info("Refreshed access token for user: {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(accessTokenExpiration)
                .build();
    }

    /**
     * Logout user by invalidating refresh token
     */
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenService.deleteByToken(refreshToken);
        log.info("User logged out successfully");
    }
}
