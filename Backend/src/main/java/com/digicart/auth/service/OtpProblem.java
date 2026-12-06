package com.digicart.auth.service;

import org.springframework.http.HttpStatus;

public class OtpProblem extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public OtpProblem(HttpStatus status, String code, String message) {
        super(message); this.status=status; this.code=code;
    }
    public HttpStatus getStatus() { return status; }
    public String getCode() { return code; }
}
