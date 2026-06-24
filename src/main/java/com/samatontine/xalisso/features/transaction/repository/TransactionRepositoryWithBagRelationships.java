package com.samatontine.xalisso.features.transaction.repository;

import com.samatontine.xalisso.domain.Transaction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface TransactionRepositoryWithBagRelationships {
    Optional<Transaction> fetchBagRelationships(Optional<Transaction> transaction);

    List<Transaction> fetchBagRelationships(List<Transaction> transactions);

    Page<Transaction> fetchBagRelationships(Page<Transaction> transactions);
}
