package com.samatontine.xalisso.features.membership.repository;

import com.samatontine.xalisso.domain.TontineMembership;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TontineMembership entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TontineMembershipRepository extends JpaRepository<TontineMembership, Long> {}
