package test.oauth2.google.GoogleOauthe2.entity;

import jakarta.persistence.*;
import lombok.Data;
import test.oauth2.google.GoogleOauthe2.util.UserType;

@Entity
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "google_id", unique = true)
    private String googleId;

    @Column(name = "fullName")
    private String fullName;

    @Column(name = "username")
    private String userName;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "phone_number", unique = true)
    private String phoneNumber;

    @Column(name = "user_type")
    private UserType userType;

    @Column(name = "password",nullable = false)
    private String password;
}
