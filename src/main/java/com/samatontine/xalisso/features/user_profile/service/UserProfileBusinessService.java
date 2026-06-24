package com.samatontine.xalisso.features.user_profile.service;

import com.samatontine.xalisso.domain.User;
import com.samatontine.xalisso.features.user_account.repository.UserRepository;
import com.samatontine.xalisso.features.user_account.service.UserService;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import com.samatontine.xalisso.features.user_profile.repository.UserProfileRepository;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business service for UserProfile operations.
 * Handles synchronization between UserProfile and User entities.
 */
@Service
@Transactional
public class UserProfileBusinessService {

    private static final Logger LOG = LoggerFactory.getLogger(UserProfileBusinessService.class);

    private final UserProfileService userProfileService;
    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public UserProfileBusinessService(
        UserProfileService userProfileService,
        UserProfileRepository userProfileRepository,
        UserRepository userRepository,
        UserService userService
    ) {
        this.userProfileService = userProfileService;
        this.userProfileRepository = userProfileRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    /**
     * Update UserProfile and synchronize changes to linked User account.
     */
    public UserProfileDTO updateUserProfile(UserProfileDTO userProfileDTO) {
        Long id = userProfileDTO.getId();
        if (id == null) {
            throw new IllegalArgumentException("UserProfile id must not be null for update");
        }

        var existing = userProfileRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("UserProfile not found"));
        String oldPhone = existing.getPhoneNumber();

        // Update UserProfile
        UserProfileDTO saved = userProfileService.update(userProfileDTO);

        // Synchronize User if phone number changed
        String newPhone = saved.getPhoneNumber();
        if (newPhone != null && !newPhone.equals(oldPhone)) {
            Optional<User> userOpt = userRepository.findOneByLogin(oldPhone);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                String newLogin = newPhone.toLowerCase();
                String newEmail = newLogin + "@xalisso.com";
                LOG.info("Synchronizing User login/email: {} -> {}", user.getLogin(), newLogin);
                userService.updateLoginAndEmail(user.getId(), newLogin, newEmail);
            }
        }

        return saved;
    }

    /**
     * Partial update UserProfile with synchronization.
     */
    public Optional<UserProfileDTO> partialUpdateUserProfile(UserProfileDTO userProfileDTO) {
        Long id = userProfileDTO.getId();
        if (id == null) {
            throw new IllegalArgumentException("UserProfile id must not be null for partial update");
        }

        var existing = userProfileRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("UserProfile not found"));
        String oldPhone = existing.getPhoneNumber();

        Optional<UserProfileDTO> result = userProfileService.partialUpdate(userProfileDTO);

        result.ifPresent(saved -> {
            String newPhone = saved.getPhoneNumber();
            if (newPhone != null && !newPhone.equals(oldPhone)) {
                userRepository.findOneByLogin(oldPhone).ifPresent(user -> {
                    String newLogin = newPhone.toLowerCase();
                    String newEmail = newLogin + "@xalisso.com";
                    LOG.info("Synchronizing User login/email: {} -> {}", user.getLogin(), newLogin);
                    userService.updateLoginAndEmail(user.getId(), newLogin, newEmail);
                });
            }
        });

        return result;
    }
}
