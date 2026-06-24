package com.samatontine.xalisso.features.authentication.repository;

import com.samatontine.xalisso.domain.Otp;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Otp entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {
    Optional<Otp> findByPhoneNumberAndIndicative(String phoneNumber, String indicative);
    List<Otp> findAllByPhoneNumberAndIndicative(String phoneNumber, String indicative);
}
