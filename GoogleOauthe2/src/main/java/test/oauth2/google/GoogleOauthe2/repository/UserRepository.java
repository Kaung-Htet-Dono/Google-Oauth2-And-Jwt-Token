package test.oauth2.google.GoogleOauthe2.repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import test.oauth2.google.GoogleOauthe2.entity.User;

import java.util.Optional;

public interface UserRepository extends BaseRepo<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByGoogleId(String googleId);
}
