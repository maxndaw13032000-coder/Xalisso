package com.samatontine.xalisso.features.transaction.repository;

import com.samatontine.xalisso.domain.Transaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class TransactionRepositoryWithBagRelationshipsImpl implements TransactionRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String TRANSACTIONS_PARAMETER = "transactions";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Transaction> fetchBagRelationships(Optional<Transaction> transaction) {
        return transaction.map(this::fetchTontines);
    }

    @Override
    public Page<Transaction> fetchBagRelationships(Page<Transaction> transactions) {
        return new PageImpl<>(
            fetchBagRelationships(transactions.getContent()),
            transactions.getPageable(),
            transactions.getTotalElements()
        );
    }

    @Override
    public List<Transaction> fetchBagRelationships(List<Transaction> transactions) {
        return Optional.of(transactions).map(this::fetchTontines).orElse(Collections.emptyList());
    }

    Transaction fetchTontines(Transaction result) {
        return entityManager
            .createQuery(
                "select transaction from Transaction transaction left join fetch transaction.tontines where transaction.id = :id",
                Transaction.class
            )
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Transaction> fetchTontines(List<Transaction> transactions) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, transactions.size()).forEach(index -> order.put(transactions.get(index).getId(), index));
        List<Transaction> result = entityManager
            .createQuery(
                "select transaction from Transaction transaction left join fetch transaction.tontines where transaction in :transactions",
                Transaction.class
            )
            .setParameter(TRANSACTIONS_PARAMETER, transactions)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
