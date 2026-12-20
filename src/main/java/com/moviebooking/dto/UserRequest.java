
package com.moviebooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserRequest {

    @NotBlank(message = "Name is required")
    private final String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private final String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^[6-9][0-9]{9}$",
            message = "Please provide a valid 10-digit mobile number"
    )
    private final String phoneNumber;

    @NotBlank(message = "Password is required")
    @Size(
            min = 6,
            max = 72,
            message = "Password must contain between 6 and 72 characters"
    )
    private final String password;

    public UserRequest(
            String name,
            String email,
            String phoneNumber,
            String password
    ) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPassword() {
        return password;
    }
}
