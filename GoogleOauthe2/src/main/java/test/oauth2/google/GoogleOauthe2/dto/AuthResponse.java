package test.oauth2.google.GoogleOauthe2.dto;

// The tokens your backend hands back to the mobile app once Google's
// identity has been verified and the local user is resolved.
public record AuthResponse(
        String accessToken,
        String refreshToken,
        boolean isFirstTimeLogin
) {
}
