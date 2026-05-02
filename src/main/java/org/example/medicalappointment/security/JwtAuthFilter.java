package org.example.medicalappointment.security;

import org.example.medicalappointment.auth.repository.AuthTokenBlacklistRepository;
import org.example.medicalappointment.user.entity.User;
import org.example.medicalappointment.user.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Per-request JWT authentication filter.
 *
 * <p>Extracts bearer token from the Authorization header, validates it, and
 * populates the Spring Security context when the token maps to an active user.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepo;
    private final AuthTokenBlacklistRepository tokenBlacklistRepo;
    private final TokenHashService tokenHashService;
    private final ResponseWriter responseWriter;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            if (jwtService.isValid(token)) {
                String tokenHash = tokenHashService.sha256(token);
                if (tokenBlacklistRepo.existsByTokenHashAndExpiresAtAfter(tokenHash, LocalDateTime.now())) {
                    log.info("Rejected revoked token (hash={})", tokenHash.substring(0, 12));
                    responseWriter.writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "TOKEN_REVOKED", "Token đã bị thu hồi");
                    return;
                }

                String email = jwtService.extractEmail(token);
                String role = jwtService.extractRole(token);

                User user = userRepo.findByEmail(email).orElse(null);
                if (user != null && user.isActive()) {
                    CustomUserDetails userDetails = new CustomUserDetails(user);

                    UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                            userDetails, null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role)));

                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        } catch (Exception e) {
            log.debug("Invalid token: {}", e.getMessage());
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}
