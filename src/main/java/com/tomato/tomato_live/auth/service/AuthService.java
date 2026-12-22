
package com.tomato.tomato_live.auth.service;

import com.tomato.tomato_live.auth.dto.LoginRequest;
import com.tomato.tomato_live.auth.dto.LoginResponse;
import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.common.exception.BadRequestException;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "Password must not exceed 72 UTF-8 bytes"
            );
        }

        Authentication authentication =
                authenticationManager.authenticate(

                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.password()
                        )
                );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        String accessToken =
                jwtService.generateToken(userDetails);

        return new LoginResponse(
                accessToken,
                "Bearer",
                jwtService.getExpirationSeconds(),
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getRole()
        );
    }
}
