package com.samatontine.xalisso.features.membership.controller;

import com.samatontine.xalisso.features.membership.dto.TontineMembershipDTO;
import com.samatontine.xalisso.features.membership.repository.TontineMembershipRepository;
import com.samatontine.xalisso.features.membership.service.TontineMembershipService;
import com.samatontine.xalisso.web.rest.errors.BadRequestAlertException;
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
 * REST controller for managing {@link com.samatontine.xalisso.domain.TontineMembership}.
 */
@RestController
@RequestMapping("/api/tontine-memberships")
public class TontineMembershipResource {

    private static final Logger LOG = LoggerFactory.getLogger(TontineMembershipResource.class);

    private static final String ENTITY_NAME = "tontineMembership";

    @Value("${jhipster.clientApp.name:xalisso}")
    private String applicationName;

    private final TontineMembershipService tontineMembershipService;

    private final TontineMembershipRepository tontineMembershipRepository;

    public TontineMembershipResource(
        TontineMembershipService tontineMembershipService,
        TontineMembershipRepository tontineMembershipRepository
    ) {
        this.tontineMembershipService = tontineMembershipService;
        this.tontineMembershipRepository = tontineMembershipRepository;
    }

    /**
     * {@code POST  /tontine-memberships} : Create a new tontineMembership.
     *
     * @param tontineMembershipDTO the tontineMembershipDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new tontineMembershipDTO, or with status {@code 400 (Bad Request)} if the tontineMembership has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<TontineMembershipDTO> createTontineMembership(@RequestBody TontineMembershipDTO tontineMembershipDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save TontineMembership : {}", tontineMembershipDTO);
        if (tontineMembershipDTO.getId() != null) {
            throw new BadRequestAlertException("A new tontineMembership cannot already have an ID", ENTITY_NAME, "idexists");
        }
        tontineMembershipDTO = tontineMembershipService.save(tontineMembershipDTO);
        return ResponseEntity.created(new URI("/api/tontine-memberships/" + tontineMembershipDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, tontineMembershipDTO.getId().toString()))
            .body(tontineMembershipDTO);
    }

    /**
     * {@code PUT  /tontine-memberships/:id} : Updates an existing tontineMembership.
     *
     * @param id the id of the tontineMembershipDTO to save.
     * @param tontineMembershipDTO the tontineMembershipDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tontineMembershipDTO,
     * or with status {@code 400 (Bad Request)} if the tontineMembershipDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the tontineMembershipDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TontineMembershipDTO> updateTontineMembership(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody TontineMembershipDTO tontineMembershipDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update TontineMembership : {}, {}", id, tontineMembershipDTO);
        if (tontineMembershipDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tontineMembershipDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tontineMembershipRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        tontineMembershipDTO = tontineMembershipService.update(tontineMembershipDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tontineMembershipDTO.getId().toString()))
            .body(tontineMembershipDTO);
    }

    /**
     * {@code PATCH  /tontine-memberships/:id} : Partial updates given fields of an existing tontineMembership, field will ignore if it is null
     *
     * @param id the id of the tontineMembershipDTO to save.
     * @param tontineMembershipDTO the tontineMembershipDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tontineMembershipDTO,
     * or with status {@code 400 (Bad Request)} if the tontineMembershipDTO is not valid,
     * or with status {@code 404 (Not Found)} if the tontineMembershipDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the tontineMembershipDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TontineMembershipDTO> partialUpdateTontineMembership(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody TontineMembershipDTO tontineMembershipDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update TontineMembership partially : {}, {}", id, tontineMembershipDTO);
        if (tontineMembershipDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tontineMembershipDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tontineMembershipRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TontineMembershipDTO> result = tontineMembershipService.partialUpdate(tontineMembershipDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tontineMembershipDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /tontine-memberships} : get all the Tontine Memberships.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Tontine Memberships in body.
     */
    @GetMapping("")
    public List<TontineMembershipDTO> getAllTontineMemberships() {
        LOG.debug("REST request to get all TontineMemberships");
        return tontineMembershipService.findAll();
    }

    /**
     * {@code GET  /tontine-memberships/:id} : get the "id" tontineMembership.
     *
     * @param id the id of the tontineMembershipDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the tontineMembershipDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TontineMembershipDTO> getTontineMembership(@PathVariable("id") Long id) {
        LOG.debug("REST request to get TontineMembership : {}", id);
        Optional<TontineMembershipDTO> tontineMembershipDTO = tontineMembershipService.findOne(id);
        return ResponseUtil.wrapOrNotFound(tontineMembershipDTO);
    }

    /**
     * {@code DELETE  /tontine-memberships/:id} : delete the "id" tontineMembership.
     *
     * @param id the id of the tontineMembershipDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTontineMembership(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete TontineMembership : {}", id);
        tontineMembershipService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
