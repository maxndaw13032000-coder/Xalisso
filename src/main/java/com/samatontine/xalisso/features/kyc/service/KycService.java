package com.samatontine.xalisso.features.kyc.service;

import com.samatontine.xalisso.domain.Kyc;
import com.samatontine.xalisso.features.kyc.dto.KycDTO;
import com.samatontine.xalisso.features.kyc.repository.KycRepository;
import com.samatontine.xalisso.service.mapper.KycMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.samatontine.xalisso.domain.Kyc}.
 */
@Service
@Transactional
public class KycService {

    private static final Logger LOG = LoggerFactory.getLogger(KycService.class);

    private final KycRepository kycRepository;

    private final KycMapper kycMapper;

    public KycService(KycRepository kycRepository, KycMapper kycMapper) {
        this.kycRepository = kycRepository;
        this.kycMapper = kycMapper;
    }

    /**
     * Save a kyc.
     *
     * @param kycDTO the entity to save.
     * @return the persisted entity.
     */
    public KycDTO save(KycDTO kycDTO) {
        LOG.debug("Request to save Kyc : {}", kycDTO);
        Kyc kyc = kycMapper.toEntity(kycDTO);
        kyc = kycRepository.save(kyc);
        return kycMapper.toDto(kyc);
    }

    /**
     * Update a kyc.
     *
     * @param kycDTO the entity to save.
     * @return the persisted entity.
     */
    public KycDTO update(KycDTO kycDTO) {
        LOG.debug("Request to update Kyc : {}", kycDTO);
        Kyc kyc = kycMapper.toEntity(kycDTO);
        kyc = kycRepository.save(kyc);
        return kycMapper.toDto(kyc);
    }

    /**
     * Partially update a kyc.
     *
     * @param kycDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<KycDTO> partialUpdate(KycDTO kycDTO) {
        LOG.debug("Request to partially update Kyc : {}", kycDTO);

        return kycRepository
            .findById(kycDTO.getId())
            .map(existingKyc -> {
                kycMapper.partialUpdate(existingKyc, kycDTO);

                return existingKyc;
            })
            .map(kycRepository::save)
            .map(kycMapper::toDto);
    }

    /**
     * Get all the kycs.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<KycDTO> findAll() {
        LOG.debug("Request to get all Kycs");
        return kycRepository.findAll().stream().map(kycMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     *  Get all the kycs where UserProfile is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<KycDTO> findAllWhereUserProfileIsNull() {
        LOG.debug("Request to get all kycs where UserProfile is null");
        return StreamSupport.stream(kycRepository.findAll().spliterator(), false)
            .filter(kyc -> kyc.getUserProfile() == null)
            .map(kycMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one kyc by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<KycDTO> findOne(Long id) {
        LOG.debug("Request to get Kyc : {}", id);
        return kycRepository.findById(id).map(kycMapper::toDto);
    }

    /**
     * Delete the kyc by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Kyc : {}", id);
        kycRepository.deleteById(id);
    }
}
