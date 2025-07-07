package com.sip.xsupply.auth;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.sip.xsupply.email.EmailService;
import com.sip.xsupply.email.enums.EmailTemplateName;
import com.sip.xsupply.exception.ActivationTokenException;
import com.sip.xsupply.exception.EmailAlreadyExistsException;
import com.sip.xsupply.role.RoleRepository;
import com.sip.xsupply.security.JwtService;
import com.sip.xsupply.user.*;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AuthenticationManager;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

@RequiredArgsConstructor
@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RoleRepository roleRepository;
    private final EmailService emailService;
    private final TokenRepository tokenRepository;

    @Value("${application.frontend.login.url}")
    private String frontendLoginUrl;
    @Value("${application.frontend.new-password.url}")
    private String frontendNewPwdUrl;
    @Value("${application.backend.base-url}")
    private String backendBaseUrl;



    public void register(RegistrationRequest request) {

        var userRole = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new IllegalStateException("ROLE " + request.getRole()
                        + " was not initiated"));
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("This email is already registered. Please use a different email.");
        }

        var user = User.builder()
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .accountLocked(false)
                .enabled(true)
                .roles(List.of(userRole))
                .profilePicture(backendBaseUrl + "/api/v1/default.jpg")
                .build();
        userRepository.save(user);
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        var user = ((User) auth.getPrincipal());
        var claims = buildUserClaims(user);  // Nouvelle méthode pour extraire les claims


        var jwtToken = jwtService.generateToken(claims, (User) auth.getPrincipal());
        var refreshToken = jwtService.generateRefreshToken(claims, user);  // Passons les mêmes claims

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .build();
    }

    private Map<String, Object> buildUserClaims(User user) {
        var claims = new HashMap<String, Object>();
        claims.put("fullName", user.fullName());
        claims.put("userId", user.getId());
        return claims;
    }


    private String generateAndSaveToken(User user) {
        // Generate a token
        String generatedToken = generateActivationCode(6);
        var token = Token.builder()
                .token(generatedToken)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .user(user)
                .build();
        tokenRepository.save(token);

        return generatedToken;
    }

    private String generateActivationCode(int length) {
        String characters = "0123456789";
        StringBuilder codeBuilder = new StringBuilder();

        SecureRandom secureRandom = new SecureRandom();

        for (int i = 0; i < length; i++) {
            int randomIndex = secureRandom.nextInt(characters.length());
            codeBuilder.append(characters.charAt(randomIndex));
        }

        return codeBuilder.toString();
    }



    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        final String authHeader = request.getHeader(AUTHORIZATION);
        final String refreshToken;
        final String userEmail;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }

        refreshToken = authHeader.substring(7);
        userEmail = jwtService.extractUsername(refreshToken);

        if (userEmail != null) {
            var user = this.userRepository.findByEmail(userEmail)
                    .orElseThrow();

            if (jwtService.isTokenValid(refreshToken, user)) {
                var claims = buildUserClaims(user);  // Utilisons les mêmes claims
                var token = jwtService.generateToken(claims, user);

                var authResponse = AuthenticationResponse.builder()
                        .token(token)
                        .refreshToken(refreshToken)
                        .build();

                new ObjectMapper().writeValue(response.getOutputStream(), authResponse);
            }
        }
    }


private void sendResetPasswordEmail(User user) throws MessagingException, UnsupportedEncodingException {
    String resetToken = generateAndSaveToken(user);
    String url = frontendNewPwdUrl + "?token=" + resetToken;

    Map<String, Object> emailProperties = new HashMap<>();
    emailProperties.put("username", user.fullName());
    emailProperties.put("frontendNewPwdUrl", url);



    emailService.sendEmail(
            user.getEmail(),
            EmailTemplateName.RESET_PWD,
            "Reset your password",
            emailProperties
    );
}

    public void forgetPassword(String email) throws MessagingException, UsernameNotFoundException, UnsupportedEncodingException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Email not found: " + email));
        sendResetPasswordEmail(user);


    }


    public ActivationResponse resetPasswordWithToken(String token, String newPwd)  {

        try {

            Token savedToken = tokenRepository.findByToken(token)
                .orElse(null);

        if (savedToken == null || LocalDateTime.now().isAfter(savedToken.getExpiresAt())) {
            if (savedToken != null) {
                sendResetPasswordEmail(savedToken.getUser()); // Envoie un nouvel email si le token est expiré
            }
            return ActivationResponse.builder()
                    .success(false)
                    .message("Verification Failed")
                    .errorMessage("Token has expired. A new reset link has been sent to the same email address")
                    .build();
        }

        User user = savedToken.getUser();
        user.setPassword(passwordEncoder.encode(newPwd));
        userRepository.save(user);

        savedToken.setValidatedAt(LocalDateTime.now());
        tokenRepository.save(savedToken);

        return ActivationResponse.builder()
                .success(true)
                .message("Verification Successful")
                .frontendLoginUrl(frontendLoginUrl)
                .build();

        } catch (ActivationTokenException e) {
            return ActivationResponse.builder()
                    .success(false)
                    .message("Verification Failed")
                    .errorMessage(e.getMessage())
                    .build();
        } catch (Exception e) {
            return ActivationResponse.builder()
                    .success(false)
                    .message("Verification Failed")
                    .errorMessage("An unexpected error occurred.")
                    .build();
        }
    }









}
