package com.beniamin.projecttemplatewithauth.controller;

import com.beniamin.projecttemplatewithauth.dto.JwtAuthResponseDto;
import com.beniamin.projecttemplatewithauth.dto.LoginDto;
import com.beniamin.projecttemplatewithauth.dto.SignUpDto;
import com.beniamin.projecttemplatewithauth.dto.TokenRefreshRequestDto;
import com.beniamin.projecttemplatewithauth.dto.UserInfoDto;
import com.beniamin.projecttemplatewithauth.entity.RefreshToken;
import com.beniamin.projecttemplatewithauth.entity.User;
import com.beniamin.projecttemplatewithauth.exception.TokenRefreshException;
import com.beniamin.projecttemplatewithauth.repository.UserRepository;
import com.beniamin.projecttemplatewithauth.security.JwtTokenProvider;
import com.beniamin.projecttemplatewithauth.service.AuthService;
import com.beniamin.projecttemplatewithauth.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    // Build Login REST API
    @PostMapping(value = {"/login", "/signin"})
    public ResponseEntity<JwtAuthResponseDto> login(@Valid @RequestBody LoginDto loginDto){
        String token = authService.login(loginDto);

        // Create a refresh token
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(loginDto.getUsernameOrEmail());

        JwtAuthResponseDto jwtAuthResponse = new JwtAuthResponseDto(token, refreshToken.getToken());
        return ResponseEntity.ok(jwtAuthResponse);
    }

    // Build Register REST API
    @PostMapping(value = {"/register", "/signup"})
    public ResponseEntity<String> register(@Valid @RequestBody SignUpDto signUpDto){
        String response = authService.register(signUpDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get user info by username
    @GetMapping("/user/{username}")
    public ResponseEntity<UserInfoDto> getUserInfo(@PathVariable String username){
        UserInfoDto userInfo = authService.getUserInfo(username);
        return ResponseEntity.ok(userInfo);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserInfoDto> getCurrentLoggedInUserInfo() {
        log.info("trying to get current logged in user info");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentPrincipalName = authentication.getName();
        User user = userRepository.findByUsernameOrEmail(currentPrincipalName, currentPrincipalName)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        log.info("current username: " + user.getUsername());
        return ResponseEntity.ok(convertToUserInfoDto(user));
    }

    private UserInfoDto convertToUserInfoDto(User user) {
        if (user == null) {
            return null;
        }
        UserInfoDto userInfoDto = new UserInfoDto();
        userInfoDto.setId(user.getId());
        userInfoDto.setUsername(user.getUsername());
        userInfoDto.setEmail(user.getEmail());
        userInfoDto.setRoles(user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toSet()));

        return  userInfoDto;
    }

    // Refresh token endpoint
    @PostMapping("/refreshtoken")
    public ResponseEntity<JwtAuthResponseDto> refreshToken(@Valid @RequestBody TokenRefreshRequestDto request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = tokenProvider.generateToken(user.getUsername());
                    return ResponseEntity.ok(new JwtAuthResponseDto(token, requestRefreshToken));
                })
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken,
                        "Refresh token is not in database!"));
    }

    // Logout endpoint
    @PostMapping("/logout")
    public ResponseEntity<String> logoutUser(@Valid @RequestBody TokenRefreshRequestDto request) {
        String refreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(refreshToken)
                .map(token -> {
                    refreshTokenService.deleteByUserId(token.getUser().getUsername());
                    return ResponseEntity.ok("Logout successful");
                })
                .orElseThrow(() -> new TokenRefreshException(refreshToken,
                        "Refresh token is not valid!"));
    }
}
