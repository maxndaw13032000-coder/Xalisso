package com.samatontine.xalisso.features.authentication.service;

import com.samatontine.xalisso.domain.Otp;
import com.samatontine.xalisso.domain.User;
import com.samatontine.xalisso.features.authentication.dto.OtpDTO;
import com.samatontine.xalisso.features.user_account.repository.UserRepository;
import com.samatontine.xalisso.security.DomainUserDetailsService.UserWithId;
import com.samatontine.xalisso.service.JwtService;
import com.samatontine.xalisso.web.rest.errors.OtpInvalidOrExpiredException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for phone-based OTP authentication.
 * Orchestrates OTP validation, user activation, and JWT token generation.
 */
@Service
@Transactional
public class PhoneAuthenticationService {

    private static final Logger LOG = LoggerFactory.getLogger(PhoneAuthenticationService.class);

    private final OtpService otpService;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public PhoneAuthenticationService(OtpService otpService, UserRepository userRepository, JwtService jwtService) {
        this.otpService = otpService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    /**
     * Send OTP to phone number.
     */
    public OtpDTO sendOtp(String phoneNumber, String indicative) {
        LOG.debug("Sending OTP to phone number: {}", phoneNumber);
        // delete all old otp for this phone number and indicative
        otpService.deleteAllOtpsForPhoneNumberAndIndicative(phoneNumber, indicative);
        // generate new otp
        OtpDTO otpDTO = otpService.generateOtp(phoneNumber, indicative);
        // send otp to whatsapp
        otpService.sendOtpToPhone(otpDTO);
        LOG.info("OTP sent successfully to phone number: {}", phoneNumber);
        return otpDTO;
    }

    /**
     * Verify OTP and return JWT token if successful.
     */
    public Optional<String> verifyOtp(String phoneNumber, String indicative, String code) {
        LOG.debug("Verifying OTP for phone number: {}", phoneNumber);

        Optional<Otp> otpOptional = otpService.getValidOtp(phoneNumber, indicative, code);
        if (otpOptional.isEmpty()) {
            LOG.warn("OTP verification failed for phone number: {}", phoneNumber);
            throw new OtpInvalidOrExpiredException();
        }

        Otp otp = otpOptional.orElseThrow();
        User user = userRepository
            .findOneWithAuthoritiesByLogin(phoneNumber)
            .orElseThrow(() -> new UsernameNotFoundException("User not found for phone number: " + phoneNumber));

        // Activate user if not already activated
        if (!user.isActivated()) {
            user.setActivated(true);
            user.setActivationKey(null);
            userRepository.save(user);
            LOG.debug("User activated: {}", phoneNumber);
        }

        // Build authentication
        UserWithId principal = UserWithId.fromUser(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        // Consume OTP
        otpService.deleteOtp(otp);

        // Generate JWT
        String jwt = jwtService.createToken(authentication, false);
        LOG.info("JWT token generated for phone number: {}", phoneNumber);
        return Optional.of(jwt);
    }
}
