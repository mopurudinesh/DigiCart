package com.digicart.admin.service;

import org.springframework.http.HttpStatus;

public class AdminProblem extends RuntimeException {
    private final HttpStatus status;
    private final String code;
    public AdminProblem(HttpStatus status, String code, String message) {
        super(message); this.status=status; this.code=code;
    }
    public HttpStatus getStatus() { return status; }
    public String getCode() { return code; }
}
