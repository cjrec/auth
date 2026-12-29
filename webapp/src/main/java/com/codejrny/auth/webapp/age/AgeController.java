package com.codejrny.auth.webapp.age;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * The page a user sees after login. OidcUser is the user described by the ID token.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/age")
public class AgeController {

    private final AgeApi ageApi;

    @GetMapping
    public String showPage(@AuthenticationPrincipal OidcUser user, Model model) {
        model.addAttribute("name", user.getNickName());
        return "age";
    }

    @PostMapping
    public String showAge(@AuthenticationPrincipal OidcUser user,
                          @RequestParam String dob,
                          Model model) {
        model.addAttribute("name", user.getNickName());
        try {
            AgeResponse response = ageApi.getAge(new AgeRequest(user.getNickName(), LocalDate.parse(dob.strip())));
            model.addAttribute("age", response.age());
        } catch (DateTimeParseException ex) {
            model.addAttribute("error", "Not a valid date: " + dob);
        } catch (HttpClientErrorException.Forbidden ex) {
            model.addAttribute("error", "You do not have permission to read the age (403 Forbidden).");
        } catch (RestClientException ex) {
            model.addAttribute("error", "Call to myapp failed: " + ex.getMessage());
        }
        return "age";
    }
}
