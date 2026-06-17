package test.oauth2.google.GoogleOauthe2.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import test.oauth2.google.GoogleOauthe2.dto.AuthResponse;
import test.oauth2.google.GoogleOauthe2.dto.GoogleTokenResponse;
import test.oauth2.google.GoogleOauthe2.entity.User;
import test.oauth2.google.GoogleOauthe2.repository.UserRepository;
import test.oauth2.google.GoogleOauthe2.security.JwtProvider;
import test.oauth2.google.GoogleOauthe2.util.AppType;
import test.oauth2.google.GoogleOauthe2.util.UserType;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoogleAuthService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String clientSecret;

    @Value("${spring.security.oauth2.client.registration.google.redirect-uri}")
    private String redirectUri;

    private final RestClient googleTokenClient = RestClient.builder()
            .baseUrl("https://oauth2.googleapis.com")
            .build();

    public AuthResponse authenticate(String authorizationCode, AppType appType) {
        // Step 4: exchange the one-time code for Google's tokens
        GoogleTokenResponse tokenResponse = exchangeCodeForTokens(authorizationCode);
        // Step 6: verify the ID token's signature + claims, then read identity data
        GoogleIdToken.Payload payload = verifyIdToken(tokenResponse.idToken());

        String googleId = payload.getSubject();   // "sub" - permanent unique id, never reused
        String email = payload.getEmail();
        String fullName = email.substring(0, email.indexOf("@"));

        // Step 7-8: find or create the local user record
        Optional<User> existingUser = userRepository.findByGoogleId(googleId);
        boolean isFirstTimeLogin = existingUser.isEmpty();
        User user = existingUser.orElseGet(() ->
                userRepository.save(buildNewUser(googleId, email, fullName, appType)));

        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(user.getUserName(), user.getPassword())
        );

        // Step 9: issue your own session tokens - this is what replaces
        // CurrentUserUtil/@PathVariable userId for this user going forward
        String accessToken = jwtProvider.generateToken(authentication, false);
        String refreshToken = jwtProvider.generateToken(authentication, true);

        return new AuthResponse(accessToken, refreshToken, isFirstTimeLogin);
    }

    private GoogleTokenResponse exchangeCodeForTokens(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("code", code);
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("redirect_uri", redirectUri);
        form.add("grant_type", "authorization_code");

        return googleTokenClient.post()
                .uri("/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(GoogleTokenResponse.class);
    }

    // Verifies the JWT signature against Google's public keys, plus the
    // aud/iss/exp claims. Never trust an ID token's claims without this step.
    private GoogleIdToken.Payload verifyIdToken(String idTokenString) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(clientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                throw new IllegalArgumentException("Invalid Google ID token");
            }
            return idToken.getPayload();
        } catch (GeneralSecurityException | IOException e) {
            throw new IllegalStateException("Failed to verify Google ID token", e);
        }
    }

    private User buildNewUser(String googleId, String email, String name, AppType appType) {
        User user = new User();
        user.setGoogleId(googleId);
        user.setEmail(email);
        user.setFullName(name);
        user.setUserName(email.substring(0, email.indexOf("@")));
        user.setUserType(appType == AppType.DRIVER ? UserType.DRIVER : UserType.PASSENGER);
        String psw = UUID.randomUUID().toString();
        user.setPassword(psw);
        return user;
    }
}
