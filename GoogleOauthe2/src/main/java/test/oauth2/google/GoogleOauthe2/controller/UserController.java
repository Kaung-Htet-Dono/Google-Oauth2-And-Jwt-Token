package test.oauth2.google.GoogleOauthe2.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    // After (once oauth2ResourceServer is wired in):
    // Spring Security parses and validates the Bearer token on every
    // request, then injects the verified claims here - no path variable,
    // no trusting whatever the client passes in.
    @GetMapping("/me")
    public String getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.parseLong(Objects.requireNonNull(jwt.getSubject()));
        String userType = jwt.getClaimAsString("userType");
        return "userId=" + userId + ", userType=" + userType;
    }
}
