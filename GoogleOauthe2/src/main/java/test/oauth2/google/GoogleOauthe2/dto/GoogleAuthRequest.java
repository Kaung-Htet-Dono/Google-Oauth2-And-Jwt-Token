package test.oauth2.google.GoogleOauthe2.dto;

// What the mobile app sends after Google's native sign-in SDK / Credential
// Manager hands it an authorization code.
public record GoogleAuthRequest(String code) {
}
