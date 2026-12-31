package com.codejrny.auth.myapp.age;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/age")
public class AgeController {

    private final AgeService ageService;

    @PostMapping
    public AgeResponse age(@Valid @RequestBody AgeRequest request) {
        int age = ageService.getAge(request.dob());
        return new AgeResponse(request.name(), age);
    }
}
