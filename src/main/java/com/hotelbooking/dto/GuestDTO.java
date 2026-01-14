package com.hotelbooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO для гостя
 */
public class GuestDTO {
    
    @NotBlank(message = "ФИО гостя обязательно")
    private String fullName;

    private String passportNumber;

    private String phoneNumber;

    @Email(message = "Email гостя должен быть корректным")
    private String email;

    public GuestDTO() {
    }

    public GuestDTO(String fullName, String passportNumber, String phoneNumber, String email) {
        this.fullName = fullName;
        this.passportNumber = passportNumber;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    // Getters and Setters
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
