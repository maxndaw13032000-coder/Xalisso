package com.samatontine.xalisso.features.transaction.repository;

import com.samatontine.xalisso.domain.Transaction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Transaction entity.
 *
 * When extending this class, extend TransactionRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@Repository
public interface TransactionRepository extends TransactionRepositoryWithBagRelationships, JpaRepository<Transaction, Long> {
    Optional<Transaction> findByReference(String reference);

    boolean existsByWebhookEventId(String webhookEventId);

    default Optional<Transaction> findOneWithEagerRelationships(Long id) {
        return this.fetchBagRelationships(this.findById(id));
    }

    default List<Transaction> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAll());
    }

    default Page<Transaction> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAll(pageable));
    }
}
