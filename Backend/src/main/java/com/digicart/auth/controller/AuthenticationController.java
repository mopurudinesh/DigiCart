package com.digicart.auth.controller;

import com.digicart.auth.dto.LoginRequest;
import com.digicart.auth.dto.OtpRequests.EmailRequest;
import com.digicart.auth.dto.OtpRequests.MessageResponse;
import com.digicart.auth.dto.OtpRequests.OtpAcceptedResponse;
import com.digicart.auth.dto.OtpRequests.PasswordResetRequest;
import com.digicart.auth.dto.RegistrationRequest;
import com.digicart.auth.dto.OtpRequests.VerifyEmailRequest;
import com.digicart.auth.dto.UserResponse;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.auth.service.AuthRateLimiter;
import com.digicart.auth.service.AuthenticationService;
import com.digicart.auth.service.EmailOtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@RequestMapping("/api")
public class AuthenticationController {
    private final AuthenticationService authentication;
    private final EmailOtpService emailOtp;
    private final AuthRateLimiter limiter;
    private final CsrfTokenRepository csrfTokens;
    public AuthenticationController(AuthenticationService authentication, EmailOtpService emailOtp,
            AuthRateLimiter limiter, CsrfTokenRepository csrfTokens) {
        this.authentication=authentication; this.emailOtp=emailOtp; this.limiter=limiter; this.csrfTokens=csrfTokens;
    }

    @GetMapping("/auth/csrf")
    public CsrfResponse csrf(CsrfToken token) { return new CsrfResponse(token.getToken()); }
    public record CsrfResponse(String token) { }

    @PostMapping("/users/register") @ResponseStatus(HttpStatus.ACCEPTED)
    public OtpAcceptedResponse register(@Valid @RequestBody RegistrationRequest request, HttpServletRequest http) {
        if(!limiter.allow("register",http,5,3600)) throw new TooManyAttemptsException();
        return emailOtp.requestRegistration(request);
    }
    @PostMapping("/auth/register/resend") @ResponseStatus(HttpStatus.ACCEPTED)
    public OtpAcceptedResponse resendRegistration(@Valid @RequestBody EmailRequest request,HttpServletRequest http) {
        if(!limiter.allow("register-resend",http,5,3600)) throw new TooManyAttemptsException();
        return emailOtp.resendRegistration(request.email());
    }
    @PostMapping("/auth/register/verify")
    public MessageResponse verifyRegistration(@Valid @RequestBody VerifyEmailRequest request,HttpServletRequest http) {
        if(!limiter.allow("register-verify",http,10,900)) throw new TooManyAttemptsException();
        emailOtp.verifyRegistration(request.email(),request.otp());
        return new MessageResponse("Email verified. Your customer account is ready; please sign in.");
    }
    @PostMapping("/auth/password-reset/request") @ResponseStatus(HttpStatus.ACCEPTED)
    public OtpAcceptedResponse requestPasswordReset(@Valid @RequestBody EmailRequest request,HttpServletRequest http) {
        if(!limiter.allow("password-reset-request",http,5,3600)) throw new TooManyAttemptsException();
        return emailOtp.requestPasswordReset(request.email());
    }
    @PostMapping("/auth/password-reset/confirm")
    public MessageResponse confirmPasswordReset(@Valid @RequestBody PasswordResetRequest request,HttpServletRequest http) {
        if(!limiter.allow("password-reset-confirm",http,10,900)) throw new TooManyAttemptsException();
        emailOtp.resetPassword(request.email(),request.otp(),request.newPassword());
        return new MessageResponse("Your password was changed. Please sign in with your new password.");
    }
    @PostMapping("/auth/login")
    public UserResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http, HttpServletResponse response) {
        if(!limiter.allow("login",http,10,900)) throw new TooManyAttemptsException();
        UserResponse user=authentication.login(request,response); rotateCsrf(http,response); return user;
    }
    @PostMapping("/auth/admin/login")
    public UserResponse adminLogin(@Valid @RequestBody LoginRequest request, HttpServletRequest http, HttpServletResponse response) {
        if(!limiter.allow("admin-login",http,10,900)) throw new TooManyAttemptsException();
        UserResponse user=authentication.adminLogin(request,response); rotateCsrf(http,response); return user;
    }
    @GetMapping("/users/me")
    public UserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return new UserResponse(user.id(),user.firstName(),user.lastName(),user.email(),user.role());
    }
    @PostMapping("/auth/logout")
    public LogoutResponse logout(@AuthenticationPrincipal AuthenticatedUser user, HttpServletRequest request, HttpServletResponse response) {
        authentication.logout(user,response); rotateCsrf(request,response); return new LogoutResponse("Logged out successfully");
    }
    private void rotateCsrf(HttpServletRequest request, HttpServletResponse response) { csrfTokens.saveToken(null,request,response); }
    public record LogoutResponse(String message) { }
    public static class TooManyAttemptsException extends RuntimeException { }
}
