package com.digicart.auth.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.UUID;

import com.digicart.auth.dto.LoginRequest;
import com.digicart.auth.dto.RegistrationRequest;
import com.digicart.auth.dto.UserResponse;
import com.digicart.auth.model.StoredJwtToken;
import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;
import com.digicart.auth.repository.StoredJwtTokenRepository;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.auth.security.JwtTokenHash;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class AuthenticationService {
    private static final Duration TOKEN_TTL = Duration.ofHours(1);
    private final String dummyHash;
    private final UserAccountRepository users;
    private final StoredJwtTokenRepository tokens;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final JwtTokenHash tokenHash;
    private final boolean cookieSecure;

    public AuthenticationService(UserAccountRepository users, StoredJwtTokenRepository tokens, PasswordEncoder passwords,
            JwtEncoder encoder, JwtTokenHash tokenHash, @Value("${digicart.cookie-secure:false}") boolean cookieSecure) {
        this.users=users; this.tokens=tokens; this.passwords=passwords; this.encoder=encoder; this.tokenHash=tokenHash; this.cookieSecure=cookieSecure;
        this.dummyHash=passwords.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public UserResponse register(RegistrationRequest request) {
        String email=request.email().trim().toLowerCase(Locale.ROOT);
        if(users.existsByEmailIgnoreCase(email)) throw new DuplicateAccountException();
        if(request.password().getBytes(StandardCharsets.UTF_8).length>72)
            throw new IllegalArgumentException("Password must be no longer than 72 UTF-8 bytes");
        UserAccount account=new UserAccount(request.firstName().trim(),request.lastName().trim(),email,
                passwords.encode(request.password()),normalizePhone(request.phoneNumber()),UserRole.CUSTOMER);
        try { return UserResponse.from(users.saveAndFlush(account)); }
        catch(DataIntegrityViolationException exception) { throw new DuplicateAccountException(); }
    }

    @Transactional
    public UserResponse login(LoginRequest request, HttpServletResponse response) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) throw new BadCredentialsException("Invalid email or password");
        String email=request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount user=users.findByEmailIgnoreCase(email).orElse(null);
        boolean matches=passwords.matches(request.password(), user == null ? dummyHash : user.getPasswordHash());
        if (user == null) throw new AccountNotFoundException();
        if (!user.isEnabled() || !matches) throw new BadCredentialsException("Invalid email or password");
        issueToken(user,response);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse adminLogin(LoginRequest request, HttpServletResponse response) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new BadCredentialsException("Invalid email or password");
        String email=request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount user=users.findByEmailIgnoreCase(email).orElse(null);
        boolean matches=passwords.matches(request.password(), user == null ? dummyHash : user.getPasswordHash());
        if (user == null || !user.isEnabled() || !matches)
            throw new BadCredentialsException("Invalid email or password");
        if (user.getRole() != UserRole.ADMIN) throw new AdminAccessDeniedException();
        issueToken(user,response);
        return UserResponse.from(user);
    }

    @Transactional
    public void logout(AuthenticatedUser principal, HttpServletResponse response) {
        if (principal != null) tokens.revokeByJwtId(principal.jwtId());
        clearCookie(response);
    }

    private void issueToken(UserAccount user, HttpServletResponse response) {
        Instant now=Instant.now(); Instant expiry=now.plus(TOKEN_TTL); String jti=UUID.randomUUID().toString();
        LocalDateTime createdAt=LocalDateTime.ofInstant(now,ZoneOffset.UTC);
        JwtClaimsSet claims=JwtClaimsSet.builder().issuer("digicart").issuedAt(now).expiresAt(expiry)
                .subject(user.getId().toString()).id(jti).claim("role",user.getRole().name()).build();
        String raw=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        tokens.save(new StoredJwtToken(user,tokenHash.hash(raw),jti,createdAt,LocalDateTime.ofInstant(expiry,ZoneOffset.UTC)));
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from("authToken",raw).httpOnly(true).secure(cookieSecure)
                .sameSite(cookieSecure ? "None" : "Lax").path("/").maxAge(TOKEN_TTL).build().toString());
    }
    private void clearCookie(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE,ResponseCookie.from("authToken","").httpOnly(true).secure(cookieSecure)
                .sameSite(cookieSecure ? "None" : "Lax").path("/").maxAge(Duration.ZERO).build().toString());
    }
    String normalizePhone(String input) {
        if (input == null || input.isBlank()) return null;
        try {
            var parsed=PhoneNumberUtil.getInstance().parse(input,"IN");
            if (!PhoneNumberUtil.getInstance().isValidNumber(parsed)) throw new IllegalArgumentException("Phone number is invalid");
            return PhoneNumberUtil.getInstance().format(parsed,PhoneNumberUtil.PhoneNumberFormat.E164);
        } catch (NumberParseException ex) { throw new IllegalArgumentException("Phone number is invalid"); }
    }
    public static class DuplicateAccountException extends RuntimeException { }
    public static class AccountNotFoundException extends RuntimeException { }
    public static class AdminAccessDeniedException extends RuntimeException { }
}
