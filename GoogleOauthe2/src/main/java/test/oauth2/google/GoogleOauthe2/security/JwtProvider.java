package test.oauth2.google.GoogleOauthe2.security;

import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import test.oauth2.google.GoogleOauthe2.dto.UserDetailsDTO;
import test.oauth2.google.GoogleOauthe2.service.UserService;
import test.oauth2.google.GoogleOauthe2.util.TokenType;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtProvider {

    @Value("${jwt.issuer}")
    private String issuer;
    @Value("${jwt.lifespan}")
    private int tokenLifeSpan;
    @Value("${jwt.refreshLifeSpan}")
    private int tokenRefreshSpan;
    @Value("${jwt.secret}")
    private String secret;

    private SecretKey secretKey;
    private final UserService userService;

    @PostConstruct
    public void postConstruct(){
        var bytes = Base64.getDecoder().decode(secret);
        secretKey = new SecretKeySpec(bytes, "HmacSHA256");
    }

    public String generateToken(Authentication auth, boolean isRefreshToken) {
        if (auth != null && auth.isAuthenticated()){
            UserDetailsDTO user = userService.getUserDetailsByIdentifier(auth.getName())
                    .orElseThrow(() -> new RuntimeException("Not found"));
            var issueAt = new Date();
            var calendar = Calendar.getInstance();
            calendar.setTime(issueAt);
            if (isRefreshToken){
                calendar.add(Calendar.SECOND,tokenRefreshSpan);
            }else {
                calendar.add(Calendar.SECOND, tokenLifeSpan);
            }
            return Jwts.builder()
                    .subject(auth.getName())
                    .issuer(issuer)
                    .claim("userType", user.getUserType().name())
                    .claim("type", isRefreshToken ? TokenType.REFRESHTOKENTYPE : TokenType.ACCESSTOKENTYPE)
                    .claim("userId", user.getId())
                    .claim("password", user.getPassword())
                    .issuedAt(issueAt)
                    .expiration(calendar.getTime())
                    .signWith(secretKey)
                    .compact();
        }
        return null;
    }

    public String getUsernameFromToken(String token){
       return subject(token);
    }

    private String subject(String token){
        if (!StringUtils.hasText(token)){
            return null;
        }
        return Jwts.parser()
                .requireIssuer(issuer)
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

}
