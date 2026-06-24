package com.samatontine.xalisso.web.rest;

import static com.samatontine.xalisso.domain.TontineMembershipAsserts.*;
import static com.samatontine.xalisso.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samatontine.xalisso.IntegrationTest;
import com.samatontine.xalisso.domain.TontineMembership;
import com.samatontine.xalisso.features.membership.controller.TontineMembershipResource;
import com.samatontine.xalisso.features.membership.dto.TontineMembershipDTO;
import com.samatontine.xalisso.features.membership.repository.TontineMembershipRepository;
import com.samatontine.xalisso.service.mapper.TontineMembershipMapper;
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
 * Integration tests for the {@link TontineMembershipResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class TontineMembershipResourceIT {

    private static final Integer DEFAULT_DRAW_ORDER = 1;
    private static final Integer UPDATED_DRAW_ORDER = 2;

    private static final Instant DEFAULT_JOINED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_JOINED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/tontine-memberships";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TontineMembershipRepository tontineMembershipRepository;

    @Autowired
    private TontineMembershipMapper tontineMembershipMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTontineMembershipMockMvc;

    private TontineMembership tontineMembership;

    private TontineMembership insertedTontineMembership;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TontineMembership createEntity() {
        return new TontineMembership().drawOrder(DEFAULT_DRAW_ORDER).joinedAt(DEFAULT_JOINED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TontineMembership createUpdatedEntity() {
        return new TontineMembership().drawOrder(UPDATED_DRAW_ORDER).joinedAt(UPDATED_JOINED_AT);
    }

    @BeforeEach
    void initTest() {
        tontineMembership = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTontineMembership != null) {
            tontineMembershipRepository.delete(insertedTontineMembership);
            insertedTontineMembership = null;
        }
    }

    @Test
    @Transactional
    void createTontineMembership() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the TontineMembership
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(tontineMembership);
        var returnedTontineMembershipDTO = om.readValue(
            restTontineMembershipMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineMembershipDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TontineMembershipDTO.class
        );

        // Validate the TontineMembership in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTontineMembership = tontineMembershipMapper.toEntity(returnedTontineMembershipDTO);
        assertTontineMembershipUpdatableFieldsEquals(returnedTontineMembership, getPersistedTontineMembership(returnedTontineMembership));

        insertedTontineMembership = returnedTontineMembership;
    }

    @Test
    @Transactional
    void createTontineMembershipWithExistingId() throws Exception {
        // Create the TontineMembership with an existing ID
        tontineMembership.setId(1L);
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(tontineMembership);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTontineMembershipMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineMembershipDTO)))
            .andExpect(status().isBadRequest());

        // Validate the TontineMembership in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllTontineMemberships() throws Exception {
        // Initialize the database
        insertedTontineMembership = tontineMembershipRepository.saveAndFlush(tontineMembership);

        // Get all the tontineMembershipList
        restTontineMembershipMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tontineMembership.getId().intValue())))
            .andExpect(jsonPath("$.[*].drawOrder").value(hasItem(DEFAULT_DRAW_ORDER)))
            .andExpect(jsonPath("$.[*].joinedAt").value(hasItem(DEFAULT_JOINED_AT.toString())));
    }

    @Test
    @Transactional
    void getTontineMembership() throws Exception {
        // Initialize the database
        insertedTontineMembership = tontineMembershipRepository.saveAndFlush(tontineMembership);

        // Get the tontineMembership
        restTontineMembershipMockMvc
            .perform(get(ENTITY_API_URL_ID, tontineMembership.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tontineMembership.getId().intValue()))
            .andExpect(jsonPath("$.drawOrder").value(DEFAULT_DRAW_ORDER))
            .andExpect(jsonPath("$.joinedAt").value(DEFAULT_JOINED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingTontineMembership() throws Exception {
        // Get the tontineMembership
        restTontineMembershipMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTontineMembership() throws Exception {
        // Initialize the database
        insertedTontineMembership = tontineMembershipRepository.saveAndFlush(tontineMembership);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tontineMembership
        TontineMembership updatedTontineMembership = tontineMembershipRepository.findById(tontineMembership.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTontineMembership are not directly saved in db
        em.detach(updatedTontineMembership);
        updatedTontineMembership.drawOrder(UPDATED_DRAW_ORDER).joinedAt(UPDATED_JOINED_AT);
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(updatedTontineMembership);

        restTontineMembershipMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tontineMembershipDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tontineMembershipDTO))
            )
            .andExpect(status().isOk());

        // Validate the TontineMembership in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTontineMembershipToMatchAllProperties(updatedTontineMembership);
    }

    @Test
    @Transactional
    void putNonExistingTontineMembership() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontineMembership.setId(longCount.incrementAndGet());

        // Create the TontineMembership
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(tontineMembership);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTontineMembershipMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tontineMembershipDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tontineMembershipDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TontineMembership in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTontineMembership() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontineMembership.setId(longCount.incrementAndGet());

        // Create the TontineMembership
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(tontineMembership);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMembershipMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tontineMembershipDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TontineMembership in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTontineMembership() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontineMembership.setId(longCount.incrementAndGet());

        // Create the TontineMembership
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(tontineMembership);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMembershipMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineMembershipDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TontineMembership in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTontineMembershipWithPatch() throws Exception {
        // Initialize the database
        insertedTontineMembership = tontineMembershipRepository.saveAndFlush(tontineMembership);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tontineMembership using partial update
        TontineMembership partialUpdatedTontineMembership = new TontineMembership();
        partialUpdatedTontineMembership.setId(tontineMembership.getId());

        partialUpdatedTontineMembership.drawOrder(UPDATED_DRAW_ORDER).joinedAt(UPDATED_JOINED_AT);

        restTontineMembershipMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTontineMembership.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTontineMembership))
            )
            .andExpect(status().isOk());

        // Validate the TontineMembership in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTontineMembershipUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTontineMembership, tontineMembership),
            getPersistedTontineMembership(tontineMembership)
        );
    }

    @Test
    @Transactional
    void fullUpdateTontineMembershipWithPatch() throws Exception {
        // Initialize the database
        insertedTontineMembership = tontineMembershipRepository.saveAndFlush(tontineMembership);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tontineMembership using partial update
        TontineMembership partialUpdatedTontineMembership = new TontineMembership();
        partialUpdatedTontineMembership.setId(tontineMembership.getId());

        partialUpdatedTontineMembership.drawOrder(UPDATED_DRAW_ORDER).joinedAt(UPDATED_JOINED_AT);

        restTontineMembershipMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTontineMembership.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTontineMembership))
            )
            .andExpect(status().isOk());

        // Validate the TontineMembership in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTontineMembershipUpdatableFieldsEquals(
            partialUpdatedTontineMembership,
            getPersistedTontineMembership(partialUpdatedTontineMembership)
        );
    }

    @Test
    @Transactional
    void patchNonExistingTontineMembership() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontineMembership.setId(longCount.incrementAndGet());

        // Create the TontineMembership
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(tontineMembership);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTontineMembershipMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, tontineMembershipDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tontineMembershipDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TontineMembership in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTontineMembership() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontineMembership.setId(longCount.incrementAndGet());

        // Create the TontineMembership
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(tontineMembership);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMembershipMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tontineMembershipDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TontineMembership in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTontineMembership() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontineMembership.setId(longCount.incrementAndGet());

        // Create the TontineMembership
        TontineMembershipDTO tontineMembershipDTO = tontineMembershipMapper.toDto(tontineMembership);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMembershipMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(tontineMembershipDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TontineMembership in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTontineMembership() throws Exception {
        // Initialize the database
        insertedTontineMembership = tontineMembershipRepository.saveAndFlush(tontineMembership);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tontineMembership
        restTontineMembershipMockMvc
            .perform(delete(ENTITY_API_URL_ID, tontineMembership.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return tontineMembershipRepository.count();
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

    protected TontineMembership getPersistedTontineMembership(TontineMembership tontineMembership) {
        return tontineMembershipRepository.findById(tontineMembership.getId()).orElseThrow();
    }

    protected void assertPersistedTontineMembershipToMatchAllProperties(TontineMembership expectedTontineMembership) {
        assertTontineMembershipAllPropertiesEquals(expectedTontineMembership, getPersistedTontineMembership(expectedTontineMembership));
    }

    protected void assertPersistedTontineMembershipToMatchUpdatableProperties(TontineMembership expectedTontineMembership) {
        assertTontineMembershipAllUpdatablePropertiesEquals(
            expectedTontineMembership,
            getPersistedTontineMembership(expectedTontineMembership)
        );
    }
}
