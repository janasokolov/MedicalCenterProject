package com.example.medicalcenterproject.domain.dtos;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class UserRegisterDTO {

    @Size(max = 20)
    private String firstName;

    @Size(max = 20)
    private String lastName;

    @NotBlank @Size(min = 4, max = 20)
    private String username;

    @NotBlank @Size(min = 6, max = 60)
    private String password;

    @NotBlank @Size(min = 4, max = 60)
    private String confirmPassword;

    @NotBlank
    @Email(message = "Please provide a valid email")
    private String email;

    @PastOrPresent
    private LocalDate birthday;

    public UserRegisterDTO() {
    }

    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordsMatching() {
        if (password == null || confirmPassword == null) return false;
        return password.equals(confirmPassword);
    }

    public String getFirstName() {
        return firstName;
    }

    public UserRegisterDTO setFirstName(String firstName) {
        this.firstName = firstName;
        return this;
    }

    public String getLastName() {
        return lastName;
    }

    public UserRegisterDTO setLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public String getUsername() {
        return username;
    }

    public UserRegisterDTO setUsername(String username) {
        this.username = username;
        return this;
    }

    public String getPassword() {
        return password;
    }

    public UserRegisterDTO setPassword(String password) {
        this.password = password;
        return this;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public UserRegisterDTO setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public UserRegisterDTO setEmail(String email) {
        this.email = email;
        return this;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public UserRegisterDTO setBirthday(LocalDate birthday) {
        this.birthday = birthday;
        return this;
    }

}
