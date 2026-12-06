package com.digicart.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AccountDtos {
    private AccountDtos() { }

    public record AddressRequest(
            @NotBlank @Size(max=40) String label,
            @NotBlank @Size(max=120) String recipientName,
            @NotBlank @Size(max=20) String phoneNumber,
            @NotBlank @Size(max=180) String addressLine1,
            @Size(max=180) String addressLine2,
            @NotBlank @Size(max=100) String city,
            @NotBlank @Size(max=100) String state,
            @NotBlank @Size(max=20) String postalCode,
            @NotBlank @Size(max=80) String country) { }

    public record AddressResponse(long id, String label, String recipientName, String phoneNumber,
            String addressLine1, String addressLine2, String city, String state, String postalCode,
            String country, boolean defaultAddress) { }
}
