package com.codejrny.auth.apiclient.age;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Asks for a name and date of birth, and prints the age that myapp returns.
 */
@Component
@RequiredArgsConstructor
public class AgeConsole implements CommandLineRunner {

    private final AgeApi ageApi;

    @Override
    public void run(String... args) {
        String name = IO.readln("Name (Enter to quit): ");
        while (name != null && !name.isBlank()) {
            printAge(name.strip());
            name = IO.readln("Name (Enter to quit): ");
        }
    }

    private void printAge(String name) {
        String dob = IO.readln("Date of birth (yyyy-MM-dd): ");
        if (dob == null) {
            return;
        }
        try {
            AgeResponse response = ageApi.getAge(new AgeRequest(name, LocalDate.parse(dob.strip())));
            IO.println(response.name() + " is " + response.age() + " years old");
        } catch (DateTimeParseException ex) {
            IO.println("Not a valid date: " + dob);
        } catch (OAuth2AuthorizationException ex) {
            IO.println("Could not get a token from Auth0: " + ex.getMessage());
        } catch (RestClientException ex) {
            IO.println("Call to myapp failed: " + ex.getMessage());
        }
    }
}
