package com.samatontine.xalisso.features.kyc.controller;

import com.samatontine.xalisso.features.kyc.dto.KycDTO;
import com.samatontine.xalisso.features.kyc.repository.KycRepository;
import com.samatontine.xalisso.features.kyc.service.KycService;
import com.samatontine.xalisso.web.rest.errors.BadRequestAlertException;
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
 * REST controller for managing {@link com.samatontine.xalisso.domain.Kyc}.
 */
@RestController
@RequestMapping("/api/kycs")
public class KycResource {

    private static final Logger LOG = LoggerFactory.getLogger(KycResource.class);

    private static final String ENTITY_NAME = "kyc";

    @Value("${jhipster.clientApp.name:xalisso}")
    private String applicationName;

    private final KycService kycService;

    private final KycRepository kycRepository;

    public KycResource(KycService kycService, KycRepository kycRepository) {
        this.kycService = kycService;
        this.kycRepository = kycRepository;
    }

    /**
     * {@code POST  /kycs} : Create a new kyc.
     *
     * @param kycDTO the kycDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new kycDTO, or with status {@code 400 (Bad Request)} if the kyc has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<KycDTO> createKyc(@Valid @RequestBody KycDTO kycDTO) throws URISyntaxException {
        LOG.debug("REST request to save Kyc : {}", kycDTO);
        if (kycDTO.getId() != null) {
            throw new BadRequestAlertException("A new kyc cannot already have an ID", ENTITY_NAME, "idexists");
        }
        kycDTO = kycService.save(kycDTO);
        return ResponseEntity.created(new URI("/api/kycs/" + kycDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, kycDTO.getId().toString()))
            .body(kycDTO);
    }

    /**
     * {@code PUT  /kycs/:id} : Updates an existing kyc.
     *
     * @param id the id of the kycDTO to save.
     * @param kycDTO the kycDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated kycDTO,
     * or with status {@code 400 (Bad Request)} if the kycDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the kycDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<KycDTO> updateKyc(@PathVariable(value = "id", required = false) final Long id, @Valid @RequestBody KycDTO kycDTO)
        throws URISyntaxException {
        LOG.debug("REST request to update Kyc : {}, {}", id, kycDTO);
        if (kycDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, kycDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!kycRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        kycDTO = kycService.update(kycDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, kycDTO.getId().toString()))
            .body(kycDTO);
    }

    /**
     * {@code PATCH  /kycs/:id} : Partial updates given fields of an existing kyc, field will ignore if it is null
     *
     * @param id the id of the kycDTO to save.
     * @param kycDTO the kycDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated kycDTO,
     * or with status {@code 400 (Bad Request)} if the kycDTO is not valid,
     * or with status {@code 404 (Not Found)} if the kycDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the kycDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<KycDTO> partialUpdateKyc(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody KycDTO kycDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Kyc partially : {}, {}", id, kycDTO);
        if (kycDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, kycDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!kycRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<KycDTO> result = kycService.partialUpdate(kycDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, kycDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /kycs} : get all the Kycs.
     *
     * @param filter the filter of the request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Kycs in body.
     */
    @GetMapping("")
    public List<KycDTO> getAllKycs(@RequestParam(name = "filter", required = false) String filter) {
        if ("userprofile-is-null".equals(filter)) {
            LOG.debug("REST request to get all Kycs where userProfile is null");
            return kycService.findAllWhereUserProfileIsNull();
        }
        LOG.debug("REST request to get all Kycs");
        return kycService.findAll();
    }

    /**
     * {@code GET  /kycs/:id} : get the "id" kyc.
     *
     * @param id the id of the kycDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the kycDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<KycDTO> getKyc(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Kyc : {}", id);
        Optional<KycDTO> kycDTO = kycService.findOne(id);
        return ResponseUtil.wrapOrNotFound(kycDTO);
    }

    /**
     * {@code DELETE  /kycs/:id} : delete the "id" kyc.
     *
     * @param id the id of the kycDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKyc(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Kyc : {}", id);
        kycService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
