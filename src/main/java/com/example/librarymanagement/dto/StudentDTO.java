package com.example.librarymanagement.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class StudentDTO {

    @NotBlank(message = "First name is required.")
    private String fname;

    @NotBlank(message = "Last name is required.")
    private String lname;

    @Pattern(
        regexp = "Male|Female|Other",
        message = "Gender must be either Male, Female, or Other."
    )
    private String gender;

    @NotNull(message = "Age is required.")
    @Min(value = 5, message = "Age must be at least 5.")
    @Max(value = 120, message = "Age must be less than or equal to 120.")
    private Integer age;

    @NotBlank(message = "Contact address is required.")
    private String contactAdd;

    @Email(message = "Invalid email format.")
    @NotBlank(message = "Email is required.")
    @Pattern(
        regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$",
        message = "Invalid email format. Example: user@example.com"
    )
    private String studEmail;

    @NotBlank(message = "Password is required.")
    @Size(min = 6, message = "Password must be at least 6 characters long.")
    private String studPass;
}
