package org.example.member.dto;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
public class MemberRequest {

    @NotBlank(message = "Name is empty")
    @Pattern(regexp = "^(?!0$).*$", message = "Name is empty")
    private String name;

    @NotBlank(message = "Email is required and cannot be empty.")
    @Email(message = "Email must be a well-formed email address.")
    private String email;

    @NotBlank(message = "Phone number is required and cannot be empty.")
    @Size(min = 10, max = 15, message = "Phone number must be between 10 and 15 characters.")
    private String phone;
}