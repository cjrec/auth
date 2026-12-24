package com.codejrny.auth.myapp.age;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record AgeRequest(
        @NotBlank(message = "name is required")
        String name,
        @NotNull(message = "dob is required")
        @Past(message = "dob must be in the past")
        LocalDate dob
) {
}
