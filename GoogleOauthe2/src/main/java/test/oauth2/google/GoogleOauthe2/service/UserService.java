package test.oauth2.google.GoogleOauthe2.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import test.oauth2.google.GoogleOauthe2.dto.UserDetailsDTO;
import test.oauth2.google.GoogleOauthe2.entity.User;
import test.oauth2.google.GoogleOauthe2.repository.UserRepository;

import java.util.Optional;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Optional<UserDetailsDTO> getUserDetailsByIdentifier(String identifier){
        Function<CriteriaBuilder, CriteriaQuery<UserDetailsDTO>> searchByUsernameOrPassword = criteriaBuilder -> {
            var cq = criteriaBuilder.createQuery(UserDetailsDTO.class);
            var root = cq.from(User.class);
            cq.select(criteriaBuilder.construct(
                    UserDetailsDTO.class,
                    root.get("id"),
                    root.get("googleId"),
                    root.get("fullName"),
                    root.get("userName"),
                    root.get("email"),
                    root.get("phoneNumber"),
                    root.get("userType"),
                    root.get("password")

            ));
            cq.where(
                    criteriaBuilder.or(
                            criteriaBuilder.equal(root.get("username"), identifier),
                            criteriaBuilder.equal(root.get("password"), identifier)
                    )
            );
            return cq;
        };
        return userRepository.findOne(searchByUsernameOrPassword);
    }
}
