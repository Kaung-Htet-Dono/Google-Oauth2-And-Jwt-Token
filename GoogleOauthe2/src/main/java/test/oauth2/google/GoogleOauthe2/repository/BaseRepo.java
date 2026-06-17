package test.oauth2.google.GoogleOauthe2.repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;
import java.util.function.Function;

@NoRepositoryBean
public interface BaseRepo<T, ID> extends JpaRepositoryImplementation<T,ID> {

    <R> Optional<R> findOne(Function<CriteriaBuilder, CriteriaQuery<R>> searchFunction);


}
