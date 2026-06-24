package com.samatontine.xalisso.features.kyc.repository;

import com.samatontine.xalisso.domain.Kyc;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Kyc entity.
 */
@SuppressWarnings("unused")
@Repository
public interface KycRepository extends JpaRepository<Kyc, Long> {}
