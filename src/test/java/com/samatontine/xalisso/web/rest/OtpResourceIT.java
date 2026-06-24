package com.samatontine.xalisso.web.rest;

import static com.samatontine.xalisso.domain.OtpAsserts.*;
import static com.samatontine.xalisso.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samatontine.xalisso.IntegrationTest;
import com.samatontine.xalisso.domain.Otp;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.features.authentication.dto.OtpDTO;
import com.samatontine.xalisso.features.authentication.repository.OtpRepository;
import com.samatontine.xalisso.service.mapper.OtpMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link OtpResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OtpResourceIT {

    private static final String DEFAULT_PHONE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_PHONE_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_INDICATIVE = "AAAAAAAAAA";
    private static final String UPDATED_INDICATIVE = "BBBBBBBBBB";

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final Instant DEFAULT_EXPIRATION_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_EXPIRATION_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/otps";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private OtpMapper otpMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOtpMockMvc;

    private Otp otp;

    private Otp insertedOtp;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Otp createEntity(EntityManager em) {
        Otp otp = new Otp()
            .phoneNumber(DEFAULT_PHONE_NUMBER)
            .indicative(DEFAULT_INDICATIVE)
            .code(DEFAULT_CODE)
            .expirationDate(DEFAULT_EXPIRATION_DATE);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        otp.setUserProfile(userProfile);
        return otp;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Otp createUpdatedEntity(EntityManager em) {
        Otp updatedOtp = new Otp()
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .indicative(UPDATED_INDICATIVE)
            .code(UPDATED_CODE)
            .expirationDate(UPDATED_EXPIRATION_DATE);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createUpdatedEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        updatedOtp.setUserProfile(userProfile);
        return updatedOtp;
    }

    @BeforeEach
    void initTest() {
        otp = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedOtp != null) {
            otpRepository.delete(insertedOtp);
            insertedOtp = null;
        }
    }

    @Test
    @Transactional
    void createOtp() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Otp
        OtpDTO otpDTO = otpMapper.toDto(otp);
        var returnedOtpDTO = om.readValue(
            restOtpMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            OtpDTO.class
        );

        // Validate the Otp in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedOtp = otpMapper.toEntity(returnedOtpDTO);
        assertOtpUpdatableFieldsEquals(returnedOtp, getPersistedOtp(returnedOtp));

        insertedOtp = returnedOtp;
    }

    @Test
    @Transactional
    void createOtpWithExistingId() throws Exception {
        // Create the Otp with an existing ID
        otp.setId(1L);
        OtpDTO otpDTO = otpMapper.toDto(otp);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restOtpMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Otp in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkPhoneNumberIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        otp.setPhoneNumber(null);

        // Create the Otp, which fails.
        OtpDTO otpDTO = otpMapper.toDto(otp);

        restOtpMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkIndicativeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        otp.setIndicative(null);

        // Create the Otp, which fails.
        OtpDTO otpDTO = otpMapper.toDto(otp);

        restOtpMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        otp.setCode(null);

        // Create the Otp, which fails.
        OtpDTO otpDTO = otpMapper.toDto(otp);

        restOtpMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkExpirationDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        otp.setExpirationDate(null);

        // Create the Otp, which fails.
        OtpDTO otpDTO = otpMapper.toDto(otp);

        restOtpMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllOtps() throws Exception {
        // Initialize the database
        insertedOtp = otpRepository.saveAndFlush(otp);

        // Get all the otpList
        restOtpMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(otp.getId().intValue())))
            .andExpect(jsonPath("$.[*].phoneNumber").value(hasItem(DEFAULT_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].indicative").value(hasItem(DEFAULT_INDICATIVE)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].expirationDate").value(hasItem(DEFAULT_EXPIRATION_DATE.toString())));
    }

    @Test
    @Transactional
    void getOtp() throws Exception {
        // Initialize the database
        insertedOtp = otpRepository.saveAndFlush(otp);

        // Get the otp
        restOtpMockMvc
            .perform(get(ENTITY_API_URL_ID, otp.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(otp.getId().intValue()))
            .andExpect(jsonPath("$.phoneNumber").value(DEFAULT_PHONE_NUMBER))
            .andExpect(jsonPath("$.indicative").value(DEFAULT_INDICATIVE))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.expirationDate").value(DEFAULT_EXPIRATION_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingOtp() throws Exception {
        // Get the otp
        restOtpMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOtp() throws Exception {
        // Initialize the database
        insertedOtp = otpRepository.saveAndFlush(otp);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the otp
        Otp updatedOtp = otpRepository.findById(otp.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedOtp are not directly saved in db
        em.detach(updatedOtp);
        updatedOtp
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .indicative(UPDATED_INDICATIVE)
            .code(UPDATED_CODE)
            .expirationDate(UPDATED_EXPIRATION_DATE);
        OtpDTO otpDTO = otpMapper.toDto(updatedOtp);

        restOtpMockMvc
            .perform(put(ENTITY_API_URL_ID, otpDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isOk());

        // Validate the Otp in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedOtpToMatchAllProperties(updatedOtp);
    }

    @Test
    @Transactional
    void putNonExistingOtp() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        otp.setId(longCount.incrementAndGet());

        // Create the Otp
        OtpDTO otpDTO = otpMapper.toDto(otp);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOtpMockMvc
            .perform(put(ENTITY_API_URL_ID, otpDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Otp in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchOtp() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        otp.setId(longCount.incrementAndGet());

        // Create the Otp
        OtpDTO otpDTO = otpMapper.toDto(otp);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOtpMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(otpDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Otp in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOtp() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        otp.setId(longCount.incrementAndGet());

        // Create the Otp
        OtpDTO otpDTO = otpMapper.toDto(otp);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOtpMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Otp in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateOtpWithPatch() throws Exception {
        // Initialize the database
        insertedOtp = otpRepository.saveAndFlush(otp);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the otp using partial update
        Otp partialUpdatedOtp = new Otp();
        partialUpdatedOtp.setId(otp.getId());

        partialUpdatedOtp
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .indicative(UPDATED_INDICATIVE)
            .code(UPDATED_CODE)
            .expirationDate(UPDATED_EXPIRATION_DATE);

        restOtpMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOtp.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedOtp))
            )
            .andExpect(status().isOk());

        // Validate the Otp in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertOtpUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedOtp, otp), getPersistedOtp(otp));
    }

    @Test
    @Transactional
    void fullUpdateOtpWithPatch() throws Exception {
        // Initialize the database
        insertedOtp = otpRepository.saveAndFlush(otp);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the otp using partial update
        Otp partialUpdatedOtp = new Otp();
        partialUpdatedOtp.setId(otp.getId());

        partialUpdatedOtp
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .indicative(UPDATED_INDICATIVE)
            .code(UPDATED_CODE)
            .expirationDate(UPDATED_EXPIRATION_DATE);

        restOtpMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOtp.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedOtp))
            )
            .andExpect(status().isOk());

        // Validate the Otp in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertOtpUpdatableFieldsEquals(partialUpdatedOtp, getPersistedOtp(partialUpdatedOtp));
    }

    @Test
    @Transactional
    void patchNonExistingOtp() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        otp.setId(longCount.incrementAndGet());

        // Create the Otp
        OtpDTO otpDTO = otpMapper.toDto(otp);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOtpMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, otpDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(otpDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Otp in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOtp() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        otp.setId(longCount.incrementAndGet());

        // Create the Otp
        OtpDTO otpDTO = otpMapper.toDto(otp);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOtpMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(otpDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Otp in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOtp() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        otp.setId(longCount.incrementAndGet());

        // Create the Otp
        OtpDTO otpDTO = otpMapper.toDto(otp);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOtpMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(otpDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Otp in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteOtp() throws Exception {
        // Initialize the database
        insertedOtp = otpRepository.saveAndFlush(otp);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the otp
        restOtpMockMvc.perform(delete(ENTITY_API_URL_ID, otp.getId()).accept(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return otpRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Otp getPersistedOtp(Otp otp) {
        return otpRepository.findById(otp.getId()).orElseThrow();
    }

    protected void assertPersistedOtpToMatchAllProperties(Otp expectedOtp) {
        assertOtpAllPropertiesEquals(expectedOtp, getPersistedOtp(expectedOtp));
    }

    protected void assertPersistedOtpToMatchUpdatableProperties(Otp expectedOtp) {
        assertOtpAllUpdatablePropertiesEquals(expectedOtp, getPersistedOtp(expectedOtp));
    }
}
