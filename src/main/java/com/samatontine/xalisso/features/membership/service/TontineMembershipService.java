package com.samatontine.xalisso.features.membership.service;

import com.samatontine.xalisso.domain.TontineMembership;
import com.samatontine.xalisso.features.membership.dto.TontineMembershipDTO;
import com.samatontine.xalisso.features.membership.repository.TontineMembershipRepository;
import com.samatontine.xalisso.service.mapper.TontineMembershipMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.samatontine.xalisso.domain.TontineMembership}.
 */
@Service
@Transactional
public class TontineMembershipService {

    private static final Logger LOG = LoggerFactory.getLogger(TontineMembershipService.class);

    private final TontineMembershipRepository tontineMembershipRepository;

    private final TontineMembershipMapper tontineMembershipMapper;

    public TontineMembershipService(
        TontineMembershipRepository tontineMembershipRepository,
        TontineMembershipMapper tontineMembershipMapper
    ) {
        this.tontineMembershipRepository = tontineMembershipRepository;
        this.tontineMembershipMapper = tontineMembershipMapper;
    }

    /**
     * Save a tontineMembership.
     *
     * @param tontineMembershipDTO the entity to save.
     * @return the persisted entity.
     */
    public TontineMembershipDTO save(TontineMembershipDTO tontineMembershipDTO) {
        LOG.debug("Request to save TontineMembership : {}", tontineMembershipDTO);
        TontineMembership tontineMembership = tontineMembershipMapper.toEntity(tontineMembershipDTO);
        tontineMembership = tontineMembershipRepository.save(tontineMembership);
        return tontineMembershipMapper.toDto(tontineMembership);
    }

    /**
     * Update a tontineMembership.
     *
     * @param tontineMembershipDTO the entity to save.
     * @return the persisted entity.
     */
    public TontineMembershipDTO update(TontineMembershipDTO tontineMembershipDTO) {
        LOG.debug("Request to update TontineMembership : {}", tontineMembershipDTO);
        TontineMembership tontineMembership = tontineMembershipMapper.toEntity(tontineMembershipDTO);
        tontineMembership = tontineMembershipRepository.save(tontineMembership);
        return tontineMembershipMapper.toDto(tontineMembership);
    }

    /**
     * Partially update a tontineMembership.
     *
     * @param tontineMembershipDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TontineMembershipDTO> partialUpdate(TontineMembershipDTO tontineMembershipDTO) {
        LOG.debug("Request to partially update TontineMembership : {}", tontineMembershipDTO);

        return tontineMembershipRepository
            .findById(tontineMembershipDTO.getId())
            .map(existingTontineMembership -> {
                tontineMembershipMapper.partialUpdate(existingTontineMembership, tontineMembershipDTO);

                return existingTontineMembership;
            })
            .map(tontineMembershipRepository::save)
            .map(tontineMembershipMapper::toDto);
    }

    /**
     * Get all the tontineMemberships.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<TontineMembershipDTO> findAll() {
        LOG.debug("Request to get all TontineMemberships");
        return tontineMembershipRepository
            .findAll()
            .stream()
            .map(tontineMembershipMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one tontineMembership by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TontineMembershipDTO> findOne(Long id) {
        LOG.debug("Request to get TontineMembership : {}", id);
        return tontineMembershipRepository.findById(id).map(tontineMembershipMapper::toDto);
    }

    /**
     * Delete the tontineMembership by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete TontineMembership : {}", id);
        tontineMembershipRepository.deleteById(id);
    }
}
