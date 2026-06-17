package test.oauth2.google.GoogleOauthe2.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

import java.util.Optional;
import java.util.function.Function;

public class BaseRepoImpl<T,ID> extends SimpleJpaRepository<T,ID> implements BaseRepo<T,ID> {

    private final EntityManager entityManager;

    public BaseRepoImpl(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityManager = entityManager;
    }

    @Override
    public <R> Optional<R> findOne(Function<CriteriaBuilder, CriteriaQuery<R>> searchFunction) {
        var cq = searchFunction.apply(entityManager.getCriteriaBuilder());
        return entityManager.createQuery(cq).getResultStream().findFirst();
    }
}
