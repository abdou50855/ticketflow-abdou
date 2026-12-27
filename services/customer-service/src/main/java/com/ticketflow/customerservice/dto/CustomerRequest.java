package com.ticketflow.customerservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        String phone,
        String role) {

    public CustomerRequest(String firstName, String lastName, String email, String phone) {
        this(firstName, lastName, email, phone, "CUSTOMER");
    }
}
