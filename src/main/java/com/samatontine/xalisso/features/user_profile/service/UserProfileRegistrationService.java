package com.samatontine.xalisso.features.user_profile.service;

import com.samatontine.xalisso.domain.User;
import com.samatontine.xalisso.features.authentication.service.PhoneAuthenticationService;
import com.samatontine.xalisso.features.user_account.dto.AdminUserDTO;
import com.samatontine.xalisso.features.user_account.service.UserService;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import com.samatontine.xalisso.features.user_profile.repository.UserProfileRepository;
import com.samatontine.xalisso.service.mapper.UserMapper;
import com.samatontine.xalisso.web.rest.errors.PhoneNumberAlreadyUsedException;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for UserProfile registration.
 * Orchestrates user account creation, profile creation, and OTP sending.
 */
@Service
@Transactional
public class UserProfileRegistrationService {

    private static final Logger LOG = LoggerFactory.getLogger(UserProfileRegistrationService.class);

    private final UserService userService;
    private final UserProfileService userProfileService;
    private final UserProfileRepository userProfileRepository;
    private final UserMapper userMapper;
    private final PhoneAuthenticationService phoneAuthenticationService;

    public UserProfileRegistrationService(
        UserService userService,
        UserProfileService userProfileService,
        UserProfileRepository userProfileRepository,
        UserMapper userMapper,
        PhoneAuthenticationService phoneAuthenticationService
    ) {
        this.userService = userService;
        this.userProfileService = userProfileService;
        this.userProfileRepository = userProfileRepository;
        this.userMapper = userMapper;
        this.phoneAuthenticationService = phoneAuthenticationService;
    }

    /**
     * Register new UserProfile with linked User account.
     * Creates active user and sends OTP to complete registration.
     */
    public UserProfileDTO registerUserProfile(UserProfileDTO userProfileDTO) {
        if (userProfileRepository.findByPhoneNumber(userProfileDTO.getPhoneNumber()).isPresent()) {
            throw new PhoneNumberAlreadyUsedException();
        }

        // Create linked User account
        AdminUserDTO adminUserDTO = new AdminUserDTO();
        adminUserDTO.setLogin(userProfileDTO.getPhoneNumber());
        adminUserDTO.setFirstName(userProfileDTO.getFirstName());
        adminUserDTO.setLastName(userProfileDTO.getLastName());
        adminUserDTO.setEmail(userProfileDTO.getPhoneNumber() + "@xalisso.com");
        adminUserDTO.setActivated(true);
        adminUserDTO.setAuthorities(Set.of("ROLE_USER"));

        User user = userService.createUser(adminUserDTO);
        userProfileDTO.setUser(userMapper.userToUserDTO(user));

        // Initialize verification flags
        if (userProfileDTO.getIsVerify() == null) {
            userProfileDTO.setIsVerify(false);
        }
        if (userProfileDTO.getIsKycVerified() == null) {
            userProfileDTO.setIsKycVerified(false);
        }

        // Save UserProfile
        UserProfileDTO savedUserProfileDTO = userProfileService.save(userProfileDTO);

        // Send OTP for phone verification
        phoneAuthenticationService.sendOtp(savedUserProfileDTO.getPhoneNumber(), savedUserProfileDTO.getIndicative());

        LOG.info("Registered new UserProfile for phone number: {}", savedUserProfileDTO.getPhoneNumber());
        return savedUserProfileDTO;
    }
}
