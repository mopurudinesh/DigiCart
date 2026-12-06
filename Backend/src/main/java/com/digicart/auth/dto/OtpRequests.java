package com.digicart.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class OtpRequests {
    private OtpRequests() { }

    public record EmailRequest(@NotBlank @Email @Size(max=254) String email) { }
    public record VerifyEmailRequest(@NotBlank @Email @Size(max=254) String email,
            @NotBlank @Pattern(regexp="[0-9]{6}", message="Enter the 6-digit verification code") String otp) { }
    public record PasswordResetRequest(@NotBlank @Email @Size(max=254) String email,
            @NotBlank @Pattern(regexp="[0-9]{6}", message="Enter the 6-digit verification code") String otp,
            @NotBlank @Size(min=8,max=72) @Pattern(regexp="^(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).+$",
                    message="Password must contain an uppercase letter, a number, and a special character") String newPassword) { }
    public record OtpAcceptedResponse(String message, int expiresInSeconds) { }
    public record MessageResponse(String message) { }
}
