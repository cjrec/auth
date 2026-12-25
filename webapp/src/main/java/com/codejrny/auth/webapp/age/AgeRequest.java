package com.codejrny.auth.webapp.age;

import java.time.LocalDate;

public record AgeRequest(String name, LocalDate dob) {
}
