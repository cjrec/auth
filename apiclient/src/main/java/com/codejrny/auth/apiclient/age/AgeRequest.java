package com.codejrny.auth.apiclient.age;

import java.time.LocalDate;

public record AgeRequest(String name, LocalDate dob) {
}
