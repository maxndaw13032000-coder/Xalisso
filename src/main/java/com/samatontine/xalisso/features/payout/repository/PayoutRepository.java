package com.samatontine.xalisso.features.payout.repository;

import com.samatontine.xalisso.domain.Payout;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Payout entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PayoutRepository extends JpaRepository<Payout, Long> {}
