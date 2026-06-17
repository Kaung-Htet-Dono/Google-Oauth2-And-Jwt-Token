package test.oauth2.google.GoogleOauthe2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import test.oauth2.google.GoogleOauthe2.dto.AuthResponse;
import test.oauth2.google.GoogleOauthe2.dto.GoogleAuthRequest;
import test.oauth2.google.GoogleOauthe2.service.GoogleAuthService;
import test.oauth2.google.GoogleOauthe2.util.AppType;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class GoogleAuthController {

    private final GoogleAuthService googleAuthService;

    // Step 3 in the diagram: mobile app sends the authorization code it got
    // from Google straight to this endpoint.
    @PostMapping("/google")
    public ResponseEntity<AuthResponse> loginWithGoogle(
            @RequestBody GoogleAuthRequest request,
            @RequestHeader("App-Type") AppType appType) {

        AuthResponse response = googleAuthService.authenticate(request.code(), appType);
        return ResponseEntity.ok(response);
    }
}
