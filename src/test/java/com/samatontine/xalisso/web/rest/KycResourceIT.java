package com.samatontine.xalisso.web.rest;

import static com.samatontine.xalisso.domain.KycAsserts.*;
import static com.samatontine.xalisso.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samatontine.xalisso.IntegrationTest;
import com.samatontine.xalisso.domain.Kyc;
import com.samatontine.xalisso.features.kyc.controller.KycResource;
import com.samatontine.xalisso.features.kyc.dto.KycDTO;
import com.samatontine.xalisso.features.kyc.repository.KycRepository;
import com.samatontine.xalisso.service.mapper.KycMapper;
import jakarta.persistence.EntityManager;
import java.util.Base64;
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
 * Integration tests for the {@link KycResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class KycResourceIT {

    private static final String DEFAULT_ID_CARD_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_ID_CARD_NUMBER = "BBBBBBBBBB";

    private static final byte[] DEFAULT_ID_CARD_RECTO = TestUtil.createByteArray(1, "0");
    private static final byte[] UPDATED_ID_CARD_RECTO = TestUtil.createByteArray(1, "1");
    private static final String DEFAULT_ID_CARD_RECTO_CONTENT_TYPE = "image/jpg";
    private static final String UPDATED_ID_CARD_RECTO_CONTENT_TYPE = "image/png";

    private static final byte[] DEFAULT_ID_CARD_VERSO = TestUtil.createByteArray(1, "0");
    private static final byte[] UPDATED_ID_CARD_VERSO = TestUtil.createByteArray(1, "1");
    private static final String DEFAULT_ID_CARD_VERSO_CONTENT_TYPE = "image/jpg";
    private static final String UPDATED_ID_CARD_VERSO_CONTENT_TYPE = "image/png";

    private static final String ENTITY_API_URL = "/api/kycs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private KycRepository kycRepository;

    @Autowired
    private KycMapper kycMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restKycMockMvc;

    private Kyc kyc;

    private Kyc insertedKyc;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Kyc createEntity() {
        return new Kyc()
            .idCardNumber(DEFAULT_ID_CARD_NUMBER)
            .idCardRecto(DEFAULT_ID_CARD_RECTO)
            .idCardRectoContentType(DEFAULT_ID_CARD_RECTO_CONTENT_TYPE)
            .idCardVerso(DEFAULT_ID_CARD_VERSO)
            .idCardVersoContentType(DEFAULT_ID_CARD_VERSO_CONTENT_TYPE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Kyc createUpdatedEntity() {
        return new Kyc()
            .idCardNumber(UPDATED_ID_CARD_NUMBER)
            .idCardRecto(UPDATED_ID_CARD_RECTO)
            .idCardRectoContentType(UPDATED_ID_CARD_RECTO_CONTENT_TYPE)
            .idCardVerso(UPDATED_ID_CARD_VERSO)
            .idCardVersoContentType(UPDATED_ID_CARD_VERSO_CONTENT_TYPE);
    }

    @BeforeEach
    void initTest() {
        kyc = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedKyc != null) {
            kycRepository.delete(insertedKyc);
            insertedKyc = null;
        }
    }

    @Test
    @Transactional
    void createKyc() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Kyc
        KycDTO kycDTO = kycMapper.toDto(kyc);
        var returnedKycDTO = om.readValue(
            restKycMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(kycDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            KycDTO.class
        );

        // Validate the Kyc in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedKyc = kycMapper.toEntity(returnedKycDTO);
        assertKycUpdatableFieldsEquals(returnedKyc, getPersistedKyc(returnedKyc));

        insertedKyc = returnedKyc;
    }

    @Test
    @Transactional
    void createKycWithExistingId() throws Exception {
        // Create the Kyc with an existing ID
        kyc.setId(1L);
        KycDTO kycDTO = kycMapper.toDto(kyc);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restKycMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(kycDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Kyc in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkIdCardNumberIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        kyc.setIdCardNumber(null);

        // Create the Kyc, which fails.
        KycDTO kycDTO = kycMapper.toDto(kyc);

        restKycMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(kycDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllKycs() throws Exception {
        // Initialize the database
        insertedKyc = kycRepository.saveAndFlush(kyc);

        // Get all the kycList
        restKycMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(kyc.getId().intValue())))
            .andExpect(jsonPath("$.[*].idCardNumber").value(hasItem(DEFAULT_ID_CARD_NUMBER)))
            .andExpect(jsonPath("$.[*].idCardRectoContentType").value(hasItem(DEFAULT_ID_CARD_RECTO_CONTENT_TYPE)))
            .andExpect(jsonPath("$.[*].idCardRecto").value(hasItem(Base64.getEncoder().encodeToString(DEFAULT_ID_CARD_RECTO))))
            .andExpect(jsonPath("$.[*].idCardVersoContentType").value(hasItem(DEFAULT_ID_CARD_VERSO_CONTENT_TYPE)))
            .andExpect(jsonPath("$.[*].idCardVerso").value(hasItem(Base64.getEncoder().encodeToString(DEFAULT_ID_CARD_VERSO))));
    }

    @Test
    @Transactional
    void getKyc() throws Exception {
        // Initialize the database
        insertedKyc = kycRepository.saveAndFlush(kyc);

        // Get the kyc
        restKycMockMvc
            .perform(get(ENTITY_API_URL_ID, kyc.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(kyc.getId().intValue()))
            .andExpect(jsonPath("$.idCardNumber").value(DEFAULT_ID_CARD_NUMBER))
            .andExpect(jsonPath("$.idCardRectoContentType").value(DEFAULT_ID_CARD_RECTO_CONTENT_TYPE))
            .andExpect(jsonPath("$.idCardRecto").value(Base64.getEncoder().encodeToString(DEFAULT_ID_CARD_RECTO)))
            .andExpect(jsonPath("$.idCardVersoContentType").value(DEFAULT_ID_CARD_VERSO_CONTENT_TYPE))
            .andExpect(jsonPath("$.idCardVerso").value(Base64.getEncoder().encodeToString(DEFAULT_ID_CARD_VERSO)));
    }

    @Test
    @Transactional
    void getNonExistingKyc() throws Exception {
        // Get the kyc
        restKycMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingKyc() throws Exception {
        // Initialize the database
        insertedKyc = kycRepository.saveAndFlush(kyc);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the kyc
        Kyc updatedKyc = kycRepository.findById(kyc.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedKyc are not directly saved in db
        em.detach(updatedKyc);
        updatedKyc
            .idCardNumber(UPDATED_ID_CARD_NUMBER)
            .idCardRecto(UPDATED_ID_CARD_RECTO)
            .idCardRectoContentType(UPDATED_ID_CARD_RECTO_CONTENT_TYPE)
            .idCardVerso(UPDATED_ID_CARD_VERSO)
            .idCardVersoContentType(UPDATED_ID_CARD_VERSO_CONTENT_TYPE);
        KycDTO kycDTO = kycMapper.toDto(updatedKyc);

        restKycMockMvc
            .perform(put(ENTITY_API_URL_ID, kycDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(kycDTO)))
            .andExpect(status().isOk());

        // Validate the Kyc in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedKycToMatchAllProperties(updatedKyc);
    }

    @Test
    @Transactional
    void putNonExistingKyc() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        kyc.setId(longCount.incrementAndGet());

        // Create the Kyc
        KycDTO kycDTO = kycMapper.toDto(kyc);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restKycMockMvc
            .perform(put(ENTITY_API_URL_ID, kycDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(kycDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Kyc in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchKyc() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        kyc.setId(longCount.incrementAndGet());

        // Create the Kyc
        KycDTO kycDTO = kycMapper.toDto(kyc);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restKycMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(kycDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Kyc in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamKyc() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        kyc.setId(longCount.incrementAndGet());

        // Create the Kyc
        KycDTO kycDTO = kycMapper.toDto(kyc);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restKycMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(kycDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Kyc in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateKycWithPatch() throws Exception {
        // Initialize the database
        insertedKyc = kycRepository.saveAndFlush(kyc);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the kyc using partial update
        Kyc partialUpdatedKyc = new Kyc();
        partialUpdatedKyc.setId(kyc.getId());

        partialUpdatedKyc.idCardNumber(UPDATED_ID_CARD_NUMBER);

        restKycMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedKyc.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedKyc))
            )
            .andExpect(status().isOk());

        // Validate the Kyc in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertKycUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedKyc, kyc), getPersistedKyc(kyc));
    }

    @Test
    @Transactional
    void fullUpdateKycWithPatch() throws Exception {
        // Initialize the database
        insertedKyc = kycRepository.saveAndFlush(kyc);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the kyc using partial update
        Kyc partialUpdatedKyc = new Kyc();
        partialUpdatedKyc.setId(kyc.getId());

        partialUpdatedKyc
            .idCardNumber(UPDATED_ID_CARD_NUMBER)
            .idCardRecto(UPDATED_ID_CARD_RECTO)
            .idCardRectoContentType(UPDATED_ID_CARD_RECTO_CONTENT_TYPE)
            .idCardVerso(UPDATED_ID_CARD_VERSO)
            .idCardVersoContentType(UPDATED_ID_CARD_VERSO_CONTENT_TYPE);

        restKycMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedKyc.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedKyc))
            )
            .andExpect(status().isOk());

        // Validate the Kyc in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertKycUpdatableFieldsEquals(partialUpdatedKyc, getPersistedKyc(partialUpdatedKyc));
    }

    @Test
    @Transactional
    void patchNonExistingKyc() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        kyc.setId(longCount.incrementAndGet());

        // Create the Kyc
        KycDTO kycDTO = kycMapper.toDto(kyc);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restKycMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, kycDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(kycDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Kyc in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchKyc() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        kyc.setId(longCount.incrementAndGet());

        // Create the Kyc
        KycDTO kycDTO = kycMapper.toDto(kyc);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restKycMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(kycDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Kyc in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamKyc() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        kyc.setId(longCount.incrementAndGet());

        // Create the Kyc
        KycDTO kycDTO = kycMapper.toDto(kyc);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restKycMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(kycDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Kyc in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteKyc() throws Exception {
        // Initialize the database
        insertedKyc = kycRepository.saveAndFlush(kyc);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the kyc
        restKycMockMvc.perform(delete(ENTITY_API_URL_ID, kyc.getId()).accept(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return kycRepository.count();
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

    protected Kyc getPersistedKyc(Kyc kyc) {
        return kycRepository.findById(kyc.getId()).orElseThrow();
    }

    protected void assertPersistedKycToMatchAllProperties(Kyc expectedKyc) {
        assertKycAllPropertiesEquals(expectedKyc, getPersistedKyc(expectedKyc));
    }

    protected void assertPersistedKycToMatchUpdatableProperties(Kyc expectedKyc) {
        assertKycAllUpdatablePropertiesEquals(expectedKyc, getPersistedKyc(expectedKyc));
    }
}
