package com.digicart.auth.security;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

import com.digicart.auth.model.StoredJwtToken;
import com.digicart.auth.repository.StoredJwtTokenRepository;
import com.digicart.auth.model.UserAccount;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class CookieJwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtDecoder decoder;
    private final StoredJwtTokenRepository tokens;
    private final JwtTokenHash tokenHash;
    public CookieJwtAuthenticationFilter(JwtDecoder decoder, StoredJwtTokenRepository tokens, JwtTokenHash tokenHash) {
        this.decoder = decoder; this.tokens = tokens; this.tokenHash = tokenHash;
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, java.io.IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null && request.getCookies() != null) {
            String raw = Arrays.stream(request.getCookies()).filter(c -> "authToken".equals(c.getName()))
                    .map(Cookie::getValue).findFirst().orElse(null);
            if (raw != null) {
                try {
                    Jwt jwt = decoder.decode(raw);
                    String jti = jwt.getId();
                    StoredJwtToken stored = jti == null ? null : tokens.findByJwtId(jti).orElse(null);
                    if (stored != null && stored.getRevokedAt() == null && stored.getExpiresAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))
                            && tokenHash.matches(stored.getTokenHash(), tokenHash.hash(raw))) {
                        UserAccount user = stored.getUser();
                        if (user.isEnabled()) {
                            AuthenticatedUser principal = new AuthenticatedUser(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getRole(), jti);
                            var auth = new UsernamePasswordAuthenticationToken(principal, null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        }
                    }
                } catch (JwtException | IllegalArgumentException ignored) {
                    // Invalid or expired cookies are anonymous; protected endpoints return the normal 401 response.
                }
            }
        }
        chain.doFilter(request, response);
    }
}
