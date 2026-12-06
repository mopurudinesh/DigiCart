package com.digicart.common.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import com.digicart.common.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.digicart.auth.service.AuthenticationService.DuplicateAccountException;
import com.digicart.auth.service.AuthenticationService.AccountNotFoundException;
import com.digicart.auth.controller.AuthenticationController.TooManyAttemptsException;
import com.digicart.cart.service.CartService.CartProblem;
import com.digicart.catalog.service.CatalogProblem;
import com.digicart.payment.service.PaymentProblem;
import com.digicart.orders.service.OrdersProblem;
import com.digicart.auth.service.AuthenticationService.AdminAccessDeniedException;
import com.digicart.admin.service.AdminProblem;
import com.digicart.auth.service.OtpProblem;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DuplicateAccountException.class)
    ResponseEntity<ApiErrorResponse> handleDuplicate(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(Instant.now(), 409,
                "ACCOUNT_ALREADY_EXISTS", "An account with this email already exists", request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ApiErrorResponse> handleCredentials(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiErrorResponse(Instant.now(), 401,
                "INVALID_CREDENTIALS", "Invalid email or password", request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(AccountNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleAccountNotFound(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(Instant.now(), 404,
                "ACCOUNT_NOT_FOUND", "No account found with this email. Create an account to continue.",
                request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(AdminAccessDeniedException.class)
    ResponseEntity<ApiErrorResponse> handleAdminDenied(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErrorResponse(Instant.now(), 403,
                "ADMIN_ACCESS_DENIED", "This account is not authorized for administrator access", request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(TooManyAttemptsException.class)
    ResponseEntity<ApiErrorResponse> handleRateLimit(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ApiErrorResponse(Instant.now(), 429,
                "RATE_LIMITED", "Too many attempts. Please try again later.", request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(OtpProblem.class)
    ResponseEntity<ApiErrorResponse> handleOtpProblem(OtpProblem exception,HttpServletRequest request) {
        return ResponseEntity.status(exception.getStatus()).body(new ApiErrorResponse(Instant.now(),
                exception.getStatus().value(),exception.getCode(),exception.getMessage(),request.getRequestURI(),Map.of()));
    }

    @ExceptionHandler(CartProblem.class)
    ResponseEntity<ApiErrorResponse> handleCartProblem(CartProblem exception, HttpServletRequest request) {
        return ResponseEntity.status(exception.getStatus()).body(new ApiErrorResponse(Instant.now(),
                exception.getStatus().value(), exception.getCode(), exception.getMessage(),
                request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(CatalogProblem.class)
    ResponseEntity<ApiErrorResponse> handleCatalogProblem(CatalogProblem exception, HttpServletRequest request) {
        return ResponseEntity.status(exception.getStatus()).body(new ApiErrorResponse(Instant.now(),
                exception.getStatus().value(), exception.getCode(), exception.getMessage(),
                request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(PaymentProblem.class)
    ResponseEntity<ApiErrorResponse> handlePaymentProblem(PaymentProblem exception, HttpServletRequest request) {
        return ResponseEntity.status(exception.getStatus()).body(new ApiErrorResponse(Instant.now(),
                exception.getStatus().value(), exception.getCode(), exception.getMessage(),
                request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(OrdersProblem.class)
    ResponseEntity<ApiErrorResponse> handleOrdersProblem(OrdersProblem exception, HttpServletRequest request) {
        return ResponseEntity.status(exception.getStatus()).body(new ApiErrorResponse(Instant.now(),
                exception.getStatus().value(), exception.getCode(), exception.getMessage(),
                request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(AdminProblem.class)
    ResponseEntity<ApiErrorResponse> handleAdminProblem(AdminProblem exception, HttpServletRequest request) {
        return ResponseEntity.status(exception.getStatus()).body(new ApiErrorResponse(Instant.now(),
                exception.getStatus().value(), exception.getCode(), exception.getMessage(), request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiErrorResponse> handleBadInput(IllegalArgumentException exception, HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ApiErrorResponse(Instant.now(), 400, "INVALID_INPUT",
                exception.getMessage(), request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return ResponseEntity.badRequest().body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                "Request validation failed",
                request.getRequestURI(),
                fieldErrors));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, HttpMediaTypeNotSupportedException.class})
    ResponseEntity<ApiErrorResponse> handleMalformedRequest(
            Exception exception,
            HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "MALFORMED_REQUEST",
                "The request body or content type is invalid",
                request.getRequestURI(),
                Map.of()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiErrorResponse> handleNotFound(
            NoResourceFoundException exception,
            HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                "NOT_FOUND",
                "The requested resource was not found",
                request.getRequestURI(),
                Map.of()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> handleUnexpected(
            Exception exception,
            HttpServletRequest request) {
        LOGGER.error("Unhandled request failure for {} {}", request.getMethod(), request.getRequestURI(), exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiErrorResponse(
                Instant.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_ERROR",
                "An unexpected error occurred",
                request.getRequestURI(),
                Map.of()));
    }
}
