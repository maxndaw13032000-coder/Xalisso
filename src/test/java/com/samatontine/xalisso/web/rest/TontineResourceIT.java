package com.samatontine.xalisso.web.rest;

import static com.samatontine.xalisso.domain.TontineAsserts.*;
import static com.samatontine.xalisso.web.rest.TestUtil.createUpdateProxyForBean;
import static com.samatontine.xalisso.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samatontine.xalisso.IntegrationTest;
import com.samatontine.xalisso.domain.Tontine;
import com.samatontine.xalisso.domain.enumeration.Frequency;
import com.samatontine.xalisso.features.tontine.controller.TontineResource;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.tontine.repository.TontineRepository;
import com.samatontine.xalisso.features.tontine.service.TontineService;
import com.samatontine.xalisso.service.mapper.TontineMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link TontineResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TontineResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_JACKPOT = new BigDecimal(1);
    private static final BigDecimal UPDATED_JACKPOT = new BigDecimal(2);

    private static final BigDecimal DEFAULT_CONTRIBUTION_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_CONTRIBUTION_AMOUNT = new BigDecimal(2);

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Integer DEFAULT_MAX_MEMBERS = 1;
    private static final Integer UPDATED_MAX_MEMBERS = 2;

    private static final Frequency DEFAULT_FREQUENCY = Frequency.DAILY;
    private static final Frequency UPDATED_FREQUENCY = Frequency.WEEKLY;

    private static final LocalDate DEFAULT_START_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_START_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final LocalDate DEFAULT_END_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_END_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final String ENTITY_API_URL = "/api/tontines";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TontineRepository tontineRepository;

    @Mock
    private TontineRepository tontineRepositoryMock;

    @Autowired
    private TontineMapper tontineMapper;

    @Mock
    private TontineService tontineServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTontineMockMvc;

    private Tontine tontine;

    private Tontine insertedTontine;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tontine createEntity() {
        return new Tontine()
            .name(DEFAULT_NAME)
            .jackpot(DEFAULT_JACKPOT)
            .contributionAmount(DEFAULT_CONTRIBUTION_AMOUNT)
            .description(DEFAULT_DESCRIPTION)
            .maxMembers(DEFAULT_MAX_MEMBERS)
            .frequency(DEFAULT_FREQUENCY)
            .startDate(DEFAULT_START_DATE)
            .endDate(DEFAULT_END_DATE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tontine createUpdatedEntity() {
        return new Tontine()
            .name(UPDATED_NAME)
            .jackpot(UPDATED_JACKPOT)
            .contributionAmount(UPDATED_CONTRIBUTION_AMOUNT)
            .description(UPDATED_DESCRIPTION)
            .maxMembers(UPDATED_MAX_MEMBERS)
            .frequency(UPDATED_FREQUENCY)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE);
    }

    @BeforeEach
    void initTest() {
        tontine = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTontine != null) {
            tontineRepository.delete(insertedTontine);
            insertedTontine = null;
        }
    }

    @Test
    @Transactional
    void createTontine() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);
        var returnedTontineDTO = om.readValue(
            restTontineMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TontineDTO.class
        );

        // Validate the Tontine in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTontine = tontineMapper.toEntity(returnedTontineDTO);
        assertTontineUpdatableFieldsEquals(returnedTontine, getPersistedTontine(returnedTontine));

        insertedTontine = returnedTontine;
    }

    @Test
    @Transactional
    void createTontineWithExistingId() throws Exception {
        // Create the Tontine with an existing ID
        tontine.setId(1L);
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tontine.setName(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkJackpotIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tontine.setJackpot(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkContributionAmountIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tontine.setContributionAmount(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkMaxMembersIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tontine.setMaxMembers(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFrequencyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tontine.setFrequency(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStartDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tontine.setStartDate(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEndDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tontine.setEndDate(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTontines() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList
        restTontineMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tontine.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].jackpot").value(hasItem(sameNumber(DEFAULT_JACKPOT))))
            .andExpect(jsonPath("$.[*].contributionAmount").value(hasItem(sameNumber(DEFAULT_CONTRIBUTION_AMOUNT))))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].maxMembers").value(hasItem(DEFAULT_MAX_MEMBERS)))
            .andExpect(jsonPath("$.[*].frequency").value(hasItem(DEFAULT_FREQUENCY.toString())))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].endDate").value(hasItem(DEFAULT_END_DATE.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTontinesWithEagerRelationshipsIsEnabled() throws Exception {
        when(tontineServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTontineMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(tontineServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTontinesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(tontineServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTontineMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(tontineRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTontine() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get the tontine
        restTontineMockMvc
            .perform(get(ENTITY_API_URL_ID, tontine.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tontine.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.jackpot").value(sameNumber(DEFAULT_JACKPOT)))
            .andExpect(jsonPath("$.contributionAmount").value(sameNumber(DEFAULT_CONTRIBUTION_AMOUNT)))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.maxMembers").value(DEFAULT_MAX_MEMBERS))
            .andExpect(jsonPath("$.frequency").value(DEFAULT_FREQUENCY.toString()))
            .andExpect(jsonPath("$.startDate").value(DEFAULT_START_DATE.toString()))
            .andExpect(jsonPath("$.endDate").value(DEFAULT_END_DATE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingTontine() throws Exception {
        // Get the tontine
        restTontineMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTontine() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tontine
        Tontine updatedTontine = tontineRepository.findById(tontine.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTontine are not directly saved in db
        em.detach(updatedTontine);
        updatedTontine
            .name(UPDATED_NAME)
            .jackpot(UPDATED_JACKPOT)
            .contributionAmount(UPDATED_CONTRIBUTION_AMOUNT)
            .description(UPDATED_DESCRIPTION)
            .maxMembers(UPDATED_MAX_MEMBERS)
            .frequency(UPDATED_FREQUENCY)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE);
        TontineDTO tontineDTO = tontineMapper.toDto(updatedTontine);

        restTontineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tontineDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isOk());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTontineToMatchAllProperties(updatedTontine);
    }

    @Test
    @Transactional
    void putNonExistingTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tontineDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTontineWithPatch() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tontine using partial update
        Tontine partialUpdatedTontine = new Tontine();
        partialUpdatedTontine.setId(tontine.getId());

        partialUpdatedTontine.jackpot(UPDATED_JACKPOT).maxMembers(UPDATED_MAX_MEMBERS).frequency(UPDATED_FREQUENCY);

        restTontineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTontine.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTontine))
            )
            .andExpect(status().isOk());

        // Validate the Tontine in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTontineUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTontine, tontine), getPersistedTontine(tontine));
    }

    @Test
    @Transactional
    void fullUpdateTontineWithPatch() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tontine using partial update
        Tontine partialUpdatedTontine = new Tontine();
        partialUpdatedTontine.setId(tontine.getId());

        partialUpdatedTontine
            .name(UPDATED_NAME)
            .jackpot(UPDATED_JACKPOT)
            .contributionAmount(UPDATED_CONTRIBUTION_AMOUNT)
            .description(UPDATED_DESCRIPTION)
            .maxMembers(UPDATED_MAX_MEMBERS)
            .frequency(UPDATED_FREQUENCY)
            .startDate(UPDATED_START_DATE)
            .endDate(UPDATED_END_DATE);

        restTontineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTontine.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTontine))
            )
            .andExpect(status().isOk());

        // Validate the Tontine in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTontineUpdatableFieldsEquals(partialUpdatedTontine, getPersistedTontine(partialUpdatedTontine));
    }

    @Test
    @Transactional
    void patchNonExistingTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, tontineDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTontine() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tontine
        restTontineMockMvc
            .perform(delete(ENTITY_API_URL_ID, tontine.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return tontineRepository.count();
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

    protected Tontine getPersistedTontine(Tontine tontine) {
        return tontineRepository.findById(tontine.getId()).orElseThrow();
    }

    protected void assertPersistedTontineToMatchAllProperties(Tontine expectedTontine) {
        assertTontineAllPropertiesEquals(expectedTontine, getPersistedTontine(expectedTontine));
    }

    protected void assertPersistedTontineToMatchUpdatableProperties(Tontine expectedTontine) {
        assertTontineAllUpdatablePropertiesEquals(expectedTontine, getPersistedTontine(expectedTontine));
    }
}
