package com.digicart.payment.service;

import org.springframework.http.HttpStatus;

public class PaymentProblem extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public PaymentProblem(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() { return status; }
    public String getCode() { return code; }
}
