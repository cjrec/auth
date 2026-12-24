package com.codejrny.auth.myapp.age;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

@Service
@RequiredArgsConstructor
public class AgeService {

    private final Clock clock;

    public int getAge(LocalDate dob) {
        return Period.between(dob, LocalDate.now(clock)).getYears();
    }
}
