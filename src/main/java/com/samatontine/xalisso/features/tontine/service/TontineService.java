package com.samatontine.xalisso.features.tontine.service;

import com.samatontine.xalisso.domain.Tontine;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.tontine.repository.TontineRepository;
import com.samatontine.xalisso.service.mapper.TontineMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.samatontine.xalisso.domain.Tontine}.
 */
@Service
@Transactional
public class TontineService {

    private static final Logger LOG = LoggerFactory.getLogger(TontineService.class);

    private final TontineRepository tontineRepository;

    private final TontineMapper tontineMapper;

    public TontineService(TontineRepository tontineRepository, TontineMapper tontineMapper) {
        this.tontineRepository = tontineRepository;
        this.tontineMapper = tontineMapper;
    }

    /**
     * Save a tontine.
     *
     * @param tontineDTO the entity to save.
     * @return the persisted entity.
     */
    public TontineDTO save(TontineDTO tontineDTO) {
        LOG.debug("Request to save Tontine : {}", tontineDTO);
        Tontine tontine = tontineMapper.toEntity(tontineDTO);
        tontine = tontineRepository.save(tontine);
        return tontineMapper.toDto(tontine);
    }

    /**
     * Update a tontine.
     *
     * @param tontineDTO the entity to save.
     * @return the persisted entity.
     */
    public TontineDTO update(TontineDTO tontineDTO) {
        LOG.debug("Request to update Tontine : {}", tontineDTO);
        Tontine tontine = tontineMapper.toEntity(tontineDTO);
        tontine = tontineRepository.save(tontine);
        return tontineMapper.toDto(tontine);
    }

    /**
     * Partially update a tontine.
     *
     * @param tontineDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<TontineDTO> partialUpdate(TontineDTO tontineDTO) {
        LOG.debug("Request to partially update Tontine : {}", tontineDTO);

        return tontineRepository
            .findById(tontineDTO.getId())
            .map(existingTontine -> {
                tontineMapper.partialUpdate(existingTontine, tontineDTO);

                return existingTontine;
            })
            .map(tontineRepository::save)
            .map(tontineMapper::toDto);
    }

    /**
     * Get all the tontines.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<TontineDTO> findAll() {
        LOG.debug("Request to get all Tontines");
        return tontineRepository.findAll().stream().map(tontineMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the tontines with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<TontineDTO> findAllWithEagerRelationships(Pageable pageable) {
        return tontineRepository.findAllWithEagerRelationships(pageable).map(tontineMapper::toDto);
    }

    /**
     * Get one tontine by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<TontineDTO> findOne(Long id) {
        LOG.debug("Request to get Tontine : {}", id);
        return tontineRepository.findOneWithEagerRelationships(id).map(tontineMapper::toDto);
    }

    /**
     * Delete the tontine by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Tontine : {}", id);
        tontineRepository.deleteById(id);
    }
}
