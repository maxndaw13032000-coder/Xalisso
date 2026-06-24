package com.samatontine.xalisso.web.rest;

import static com.samatontine.xalisso.domain.PayoutAsserts.*;
import static com.samatontine.xalisso.web.rest.TestUtil.createUpdateProxyForBean;
import static com.samatontine.xalisso.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samatontine.xalisso.IntegrationTest;
import com.samatontine.xalisso.domain.Payout;
import com.samatontine.xalisso.domain.enumeration.Operator;
import com.samatontine.xalisso.domain.enumeration.Status;
import com.samatontine.xalisso.features.payout.controller.PayoutResource;
import com.samatontine.xalisso.features.payout.dto.PayoutDTO;
import com.samatontine.xalisso.features.payout.repository.PayoutRepository;
import com.samatontine.xalisso.service.mapper.PayoutMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link PayoutResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PayoutResourceIT {

    private static final String DEFAULT_REFERENCE = "AAAAAAAAAA";
    private static final String UPDATED_REFERENCE = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(2);

    private static final Operator DEFAULT_OPERATOR = Operator.WAVE;
    private static final Operator UPDATED_OPERATOR = Operator.ORANGE_MONEY;

    private static final Status DEFAULT_STATUS = Status.DONE;
    private static final Status UPDATED_STATUS = Status.ERROR;

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/payouts";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PayoutRepository payoutRepository;

    @Autowired
    private PayoutMapper payoutMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPayoutMockMvc;

    private Payout payout;

    private Payout insertedPayout;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Payout createEntity() {
        return new Payout()
            .reference(DEFAULT_REFERENCE)
            .amount(DEFAULT_AMOUNT)
            .operator(DEFAULT_OPERATOR)
            .status(DEFAULT_STATUS)
            .createdAt(DEFAULT_CREATED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Payout createUpdatedEntity() {
        return new Payout()
            .reference(UPDATED_REFERENCE)
            .amount(UPDATED_AMOUNT)
            .operator(UPDATED_OPERATOR)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT);
    }

    @BeforeEach
    void initTest() {
        payout = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedPayout != null) {
            payoutRepository.delete(insertedPayout);
            insertedPayout = null;
        }
    }

    @Test
    @Transactional
    void createPayout() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Payout
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);
        var returnedPayoutDTO = om.readValue(
            restPayoutMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PayoutDTO.class
        );

        // Validate the Payout in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPayout = payoutMapper.toEntity(returnedPayoutDTO);
        assertPayoutUpdatableFieldsEquals(returnedPayout, getPersistedPayout(returnedPayout));

        insertedPayout = returnedPayout;
    }

    @Test
    @Transactional
    void createPayoutWithExistingId() throws Exception {
        // Create the Payout with an existing ID
        payout.setId(1L);
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPayoutMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Payout in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkReferenceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        payout.setReference(null);

        // Create the Payout, which fails.
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        restPayoutMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkAmountIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        payout.setAmount(null);

        // Create the Payout, which fails.
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        restPayoutMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkOperatorIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        payout.setOperator(null);

        // Create the Payout, which fails.
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        restPayoutMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        payout.setStatus(null);

        // Create the Payout, which fails.
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        restPayoutMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        payout.setCreatedAt(null);

        // Create the Payout, which fails.
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        restPayoutMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPayouts() throws Exception {
        // Initialize the database
        insertedPayout = payoutRepository.saveAndFlush(payout);

        // Get all the payoutList
        restPayoutMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(payout.getId().intValue())))
            .andExpect(jsonPath("$.[*].reference").value(hasItem(DEFAULT_REFERENCE)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].operator").value(hasItem(DEFAULT_OPERATOR.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }

    @Test
    @Transactional
    void getPayout() throws Exception {
        // Initialize the database
        insertedPayout = payoutRepository.saveAndFlush(payout);

        // Get the payout
        restPayoutMockMvc
            .perform(get(ENTITY_API_URL_ID, payout.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(payout.getId().intValue()))
            .andExpect(jsonPath("$.reference").value(DEFAULT_REFERENCE))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.operator").value(DEFAULT_OPERATOR.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPayout() throws Exception {
        // Get the payout
        restPayoutMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPayout() throws Exception {
        // Initialize the database
        insertedPayout = payoutRepository.saveAndFlush(payout);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the payout
        Payout updatedPayout = payoutRepository.findById(payout.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPayout are not directly saved in db
        em.detach(updatedPayout);
        updatedPayout
            .reference(UPDATED_REFERENCE)
            .amount(UPDATED_AMOUNT)
            .operator(UPDATED_OPERATOR)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT);
        PayoutDTO payoutDTO = payoutMapper.toDto(updatedPayout);

        restPayoutMockMvc
            .perform(
                put(ENTITY_API_URL_ID, payoutDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO))
            )
            .andExpect(status().isOk());

        // Validate the Payout in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPayoutToMatchAllProperties(updatedPayout);
    }

    @Test
    @Transactional
    void putNonExistingPayout() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        payout.setId(longCount.incrementAndGet());

        // Create the Payout
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPayoutMockMvc
            .perform(
                put(ENTITY_API_URL_ID, payoutDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Payout in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPayout() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        payout.setId(longCount.incrementAndGet());

        // Create the Payout
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPayoutMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(payoutDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Payout in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPayout() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        payout.setId(longCount.incrementAndGet());

        // Create the Payout
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPayoutMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(payoutDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Payout in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePayoutWithPatch() throws Exception {
        // Initialize the database
        insertedPayout = payoutRepository.saveAndFlush(payout);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the payout using partial update
        Payout partialUpdatedPayout = new Payout();
        partialUpdatedPayout.setId(payout.getId());

        partialUpdatedPayout.reference(UPDATED_REFERENCE).amount(UPDATED_AMOUNT).status(UPDATED_STATUS).createdAt(UPDATED_CREATED_AT);

        restPayoutMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPayout.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPayout))
            )
            .andExpect(status().isOk());

        // Validate the Payout in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPayoutUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedPayout, payout), getPersistedPayout(payout));
    }

    @Test
    @Transactional
    void fullUpdatePayoutWithPatch() throws Exception {
        // Initialize the database
        insertedPayout = payoutRepository.saveAndFlush(payout);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the payout using partial update
        Payout partialUpdatedPayout = new Payout();
        partialUpdatedPayout.setId(payout.getId());

        partialUpdatedPayout
            .reference(UPDATED_REFERENCE)
            .amount(UPDATED_AMOUNT)
            .operator(UPDATED_OPERATOR)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT);

        restPayoutMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPayout.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPayout))
            )
            .andExpect(status().isOk());

        // Validate the Payout in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPayoutUpdatableFieldsEquals(partialUpdatedPayout, getPersistedPayout(partialUpdatedPayout));
    }

    @Test
    @Transactional
    void patchNonExistingPayout() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        payout.setId(longCount.incrementAndGet());

        // Create the Payout
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPayoutMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, payoutDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(payoutDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Payout in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPayout() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        payout.setId(longCount.incrementAndGet());

        // Create the Payout
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPayoutMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(payoutDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Payout in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPayout() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        payout.setId(longCount.incrementAndGet());

        // Create the Payout
        PayoutDTO payoutDTO = payoutMapper.toDto(payout);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPayoutMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(payoutDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Payout in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePayout() throws Exception {
        // Initialize the database
        insertedPayout = payoutRepository.saveAndFlush(payout);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the payout
        restPayoutMockMvc
            .perform(delete(ENTITY_API_URL_ID, payout.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return payoutRepository.count();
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

    protected Payout getPersistedPayout(Payout payout) {
        return payoutRepository.findById(payout.getId()).orElseThrow();
    }

    protected void assertPersistedPayoutToMatchAllProperties(Payout expectedPayout) {
        assertPayoutAllPropertiesEquals(expectedPayout, getPersistedPayout(expectedPayout));
    }

    protected void assertPersistedPayoutToMatchUpdatableProperties(Payout expectedPayout) {
        assertPayoutAllUpdatablePropertiesEquals(expectedPayout, getPersistedPayout(expectedPayout));
    }
}
