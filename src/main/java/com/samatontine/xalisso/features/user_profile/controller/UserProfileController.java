package com.samatontine.xalisso.features.user_profile.controller;

import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import com.samatontine.xalisso.features.user_profile.repository.UserProfileRepository;
import com.samatontine.xalisso.features.user_profile.service.UserProfileBusinessService;
import com.samatontine.xalisso.features.user_profile.service.UserProfileRegistrationService;
import com.samatontine.xalisso.features.user_profile.service.UserProfileService;
import com.samatontine.xalisso.web.rest.errors.BadRequestAlertException;
import com.samatontine.xalisso.web.rest.errors.PhoneNumberAlreadyUsedException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing UserProfile.
 * Handles creation, update, retrieval and deletion of user profiles.
 */
@RestController
@RequestMapping("/api/user-profiles")
public class UserProfileController {

    private static final Logger LOG = LoggerFactory.getLogger(UserProfileController.class);
    private static final String ENTITY_NAME = "userProfile";

    @Value("${jhipster.clientApp.name:xalisso}")
    private String applicationName;

    private final UserProfileService userProfileService;
    private final UserProfileRepository userProfileRepository;
    private final UserProfileRegistrationService userProfileRegistrationService;
    private final UserProfileBusinessService userProfileBusinessService;

    public UserProfileController(
        UserProfileService userProfileService,
        UserProfileRepository userProfileRepository,
        UserProfileRegistrationService userProfileRegistrationService,
        UserProfileBusinessService userProfileBusinessService
    ) {
        this.userProfileService = userProfileService;
        this.userProfileRepository = userProfileRepository;
        this.userProfileRegistrationService = userProfileRegistrationService;
        this.userProfileBusinessService = userProfileBusinessService;
    }

    /**
     * POST /user-profiles : Create a new userProfile.
     * Creates a new user profile with linked User account and sends OTP.
     */
    @PostMapping("")
    public ResponseEntity<UserProfileDTO> createUserProfile(@Valid @RequestBody UserProfileDTO userProfileDTO) throws URISyntaxException {
        LOG.debug("REST request to create UserProfile : {}", userProfileDTO);
        if (userProfileRepository.findByPhoneNumber(userProfileDTO.getPhoneNumber()).isPresent()) {
            throw new PhoneNumberAlreadyUsedException();
        }
        UserProfileDTO savedUserProfileDTO = userProfileRegistrationService.registerUserProfile(userProfileDTO);

        return ResponseEntity.created(new URI("/api/user-profiles/" + savedUserProfileDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, savedUserProfileDTO.getId().toString()))
            .body(savedUserProfileDTO);
    }

    /**
     * PUT /user-profiles/:id : Updates an existing userProfile.
     * Synchronizes changes with linked User account.
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserProfileDTO> updateUserProfile(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody UserProfileDTO userProfileDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update UserProfile : {}, {}", id, userProfileDTO);
        if (userProfileDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userProfileDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!userProfileRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        userProfileDTO = userProfileBusinessService.updateUserProfile(userProfileDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userProfileDTO.getId().toString()))
            .body(userProfileDTO);
    }

    /**
     * PATCH /user-profiles/:id : Partial updates for userProfile.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<UserProfileDTO> partialUpdateUserProfile(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody UserProfileDTO userProfileDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update UserProfile : {}, {}", id, userProfileDTO);
        if (userProfileDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userProfileDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!userProfileRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<UserProfileDTO> result = userProfileBusinessService.partialUpdateUserProfile(userProfileDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userProfileDTO.getId().toString())
        );
    }

    /**
     * GET /user-profiles : Get all user profiles.
     */
    @GetMapping("")
    public List<UserProfileDTO> getAllUserProfiles() {
        LOG.debug("REST request to get all UserProfiles");
        return userProfileService.findAll();
    }

    /**
     * GET /user-profiles/:id : Get one userProfile by id.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable("id") Long id) {
        LOG.debug("REST request to get UserProfile : {}", id);
        Optional<UserProfileDTO> userProfileDTO = userProfileService.findOne(id);
        return ResponseUtil.wrapOrNotFound(userProfileDTO);
    }

    /**
     * DELETE /user-profiles/:id : Delete userProfile.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserProfile(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete UserProfile : {}", id);
        userProfileService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
