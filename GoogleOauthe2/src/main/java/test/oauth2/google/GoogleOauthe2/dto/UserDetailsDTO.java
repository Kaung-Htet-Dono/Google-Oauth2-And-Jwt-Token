package test.oauth2.google.GoogleOauthe2.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import test.oauth2.google.GoogleOauthe2.util.UserType;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsDTO {

    private Long id;

    private String googleId;

    private String fullName;

    private String userName;

    private String email;

    private String phoneNumber;

    private UserType userType;

    private String password;


}
