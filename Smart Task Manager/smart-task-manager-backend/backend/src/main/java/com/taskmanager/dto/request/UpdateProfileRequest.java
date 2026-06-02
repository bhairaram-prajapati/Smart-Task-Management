package com.taskmanager.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * UpdateProfileRequest DTO
 *
 * Used when user updates their profile.
 * All fields are optional — user can update just name, just email, or both.
 * Password update would be a separate endpoint (not included here for clarity).
 */
@Data
public class UpdateProfileRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Invalid email format")
    private String email;
}
