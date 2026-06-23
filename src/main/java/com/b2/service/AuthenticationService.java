package com.b2.service;

import com.b2.dto.AuthResponse;
import com.b2.dto.LoginRequest;
import com.b2.dto.RefreshRequest;
import com.b2.entity.Account;
import com.b2.entity.TokenSession;
import com.b2.repository.AccountRepository;
import com.b2.repository.TokenSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;

    private final AccountRepository accountRepository;

    private final TokenSessionRepository tokenSessionRepository;

    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Account account = accountRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        String accessToken = jwtService.generateAccessToken(account);

        String refreshToken = jwtService.generateRefreshToken(account);

        saveSession(account, refreshToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(RefreshRequest request) {

        TokenSession session = tokenSessionRepository
                .findByRefreshTokenValue(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (session.isRevoked() || session.isExpired()) {
            throw new RuntimeException("Token invalid");
        }

        Account account = session.getAccount();

        String accessToken = jwtService.generateAccessToken(account);

        return new AuthResponse(accessToken, request.getRefreshToken());
    }

    public void logout(String username) {

        Account account = accountRepository
                .findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        List<TokenSession> sessions = tokenSessionRepository
                .findAllByAccountIdAndExpiredFalseAndRevokedFalse(account.getId());

        sessions.stream()
                .forEach(session -> {
                    session.setRevoked(true);
                    session.setExpired(true);
                });

        tokenSessionRepository.saveAll(sessions);

        SecurityContextHolder.clearContext();
    }

    private void saveSession(Account account, String refreshToken) {

        TokenSession session = new TokenSession();
        session.setAccount(account);
        session.setRefreshTokenValue(refreshToken);
        session.setRevoked(false);
        session.setExpired(false);

        tokenSessionRepository.save(session);
    }
}

