package com.digicart.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.digicart.auth.model.OtpPurpose;

@Service
public class OtpMailService {
    private static final Logger LOGGER=LoggerFactory.getLogger(OtpMailService.class);
    private final JavaMailSender mailSender;
    private final String from;
    private final String storeName;

    public OtpMailService(JavaMailSender mailSender,
            @Value("${digicart.mail.from:support@digicart.local}") String from,
            @Value("${digicart.mail.store-name:DigiCart}") String storeName) {
        this.mailSender=mailSender; this.from=from; this.storeName=storeName;
    }

    public void send(String email, String otp, OtpPurpose purpose, int expiryMinutes) {
        String subject=purpose==OtpPurpose.REGISTRATION ? "Verify your DigiCart email" : "Your DigiCart password reset code";
        String action=purpose==OtpPurpose.REGISTRATION ? "finish creating your customer account" : "reset your password";
        SimpleMailMessage message=new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject(subject);
        message.setText("Your " + storeName + " verification code is " + otp + ".\n\n"
                + "Use this code to " + action + ". It expires in " + expiryMinutes
                + " minutes and can only be used once. If you did not request this, you can ignore this email.");
        try { mailSender.send(message); }
        catch (MailException exception) {
            Throwable cause=exception.getMostSpecificCause();
            LOGGER.error("DigiCart {} email delivery failed ({}): {}", purpose,
                    cause.getClass().getSimpleName(), cause.getMessage());
            throw new OtpProblem(HttpStatus.SERVICE_UNAVAILABLE,"EMAIL_UNAVAILABLE",
                    "We couldn't send the verification email right now. Please try again later.");
        }
    }
}
