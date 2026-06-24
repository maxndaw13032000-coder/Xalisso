package com.samatontine.xalisso.features.authentication.service;

import com.samatontine.xalisso.domain.Otp;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.features.authentication.dto.OtpDTO;
import com.samatontine.xalisso.features.authentication.repository.OtpRepository;
import com.samatontine.xalisso.features.notification.service.WhatsappMessagingService;
import com.samatontine.xalisso.features.user_profile.repository.UserProfileRepository;
import com.samatontine.xalisso.service.mapper.OtpMapper;
import com.samatontine.xalisso.service.mapper.UserProfileMapper;
import com.samatontine.xalisso.web.rest.errors.PhoneNumberNotFoundException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing OTP (One-Time Password) operations.
 * Handles generation, sending via WhatsApp, validation, and cleanup.
 */
@Service
@Transactional
public class OtpService {

    private static final Logger LOG = LoggerFactory.getLogger(OtpService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int OTP_VALIDITY_MINUTES = 5;
    private static final int OTP_CODE_LENGTH = 4;

    private final OtpRepository otpRepository;

    private final OtpMapper otpMapper;
    private final UserProfileRepository userProfileRepository;
    private final UserProfileMapper userProfileMapper;
    private final WhatsappMessagingService whatsappMessagingService;

    public OtpService(
        OtpRepository otpRepository,
        OtpMapper otpMapper,
        UserProfileRepository userProfileRepository,
        UserProfileMapper userProfileMapper,
        WhatsappMessagingService whatsappMessagingService
    ) {
        this.otpRepository = otpRepository;
        this.otpMapper = otpMapper;
        this.userProfileRepository = userProfileRepository;
        this.userProfileMapper = userProfileMapper;
        this.whatsappMessagingService = whatsappMessagingService;
    }

    /**
     * Generate a new OTP for the given phone number.
     */
    public OtpDTO generateOtp(String phoneNumber, String indicative) {
        UserProfile userProfile = userProfileRepository
            .findByPhoneNumber(phoneNumber)
            .orElseThrow(() -> new PhoneNumberNotFoundException());

        String otpCode = String.format("%0" + OTP_CODE_LENGTH + "d", RANDOM.nextInt((int) Math.pow(10, OTP_CODE_LENGTH)));

        OtpDTO otpDTO = new OtpDTO();
        otpDTO.setPhoneNumber(phoneNumber);
        otpDTO.setIndicative(indicative);
        otpDTO.setCode(otpCode);
        otpDTO.setExpirationDate(Instant.now().plusSeconds(Duration.ofMinutes(OTP_VALIDITY_MINUTES).getSeconds()));
        otpDTO.setUserProfile(userProfileMapper.toDto(userProfile));

        LOG.debug("Generated OTP for phone number: {}", phoneNumber);
        return save(otpDTO);
    }

    /**
     * Send OTP via WhatsApp API.
     */
    public void sendOtpToPhone(OtpDTO otpDTO) {
        LOG.debug("Sending OTP to phone number: {}", otpDTO.getPhoneNumber());
        whatsappMessagingService.sendText(otpDTO.getIndicative(), otpDTO.getPhoneNumber(), "Votre code OTP Xalisso est : " + otpDTO.getCode());
        LOG.debug("OTP sent successfully to phone number {}", otpDTO.getPhoneNumber());
    }

    /**
     * Get valid OTP if it exists and hasn't expired.
     */
    public Optional<Otp> getValidOtp(String phoneNumber, String indicative, String code) {
        return otpRepository
            .findByPhoneNumberAndIndicative(phoneNumber, indicative)
            .filter(otp -> otp.getCode().equals(code) && otp.getExpirationDate().isAfter(Instant.now()));
    }

    /**
     * Validate OTP.
     */
    public boolean validateOtp(String phoneNumber, String indicative, String code) {
        return getValidOtp(phoneNumber, indicative, code).isPresent();
    }

    /**
     * Delete OTP.
     */
    public void deleteOtp(Otp otp) {
        otpRepository.delete(otp);
        LOG.debug("OTP deleted for phone number: {}", otp.getPhoneNumber());
    }

    public void deleteAllOtpsForPhoneNumberAndIndicative(String phoneNumber, String indicative) {
        List<Otp> otps = otpRepository.findAllByPhoneNumberAndIndicative(phoneNumber, indicative);
        otpRepository.deleteAll(otps);
        LOG.debug("Deleted all OTPs for phone number: {} and indicative: {}", phoneNumber, indicative);
    }

    public OtpDTO save(OtpDTO otpDTO) {
        Otp otp = otpMapper.toEntity(otpDTO);
        otp = otpRepository.save(otp);
        return otpMapper.toDto(otp);
    }

    public OtpDTO update(OtpDTO otpDTO) {
        Otp otp = otpMapper.toEntity(otpDTO);
        otp = otpRepository.save(otp);
        return otpMapper.toDto(otp);
    }

    public Optional<OtpDTO> partialUpdate(OtpDTO otpDTO) {
        return otpRepository
            .findById(otpDTO.getId())
            .map(existingOtp -> {
                otpMapper.partialUpdate(existingOtp, otpDTO);
                return existingOtp;
            })
            .map(otpRepository::save)
            .map(otpMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<OtpDTO> findAll() {
        return otpRepository.findAll().stream().map(otpMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    @Transactional(readOnly = true)
    public Optional<OtpDTO> findOne(Long id) {
        return otpRepository.findById(id).map(otpMapper::toDto);
    }

    public void delete(Long id) {
        otpRepository.deleteById(id);
    }
}
