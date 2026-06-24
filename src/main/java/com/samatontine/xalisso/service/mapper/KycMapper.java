package com.samatontine.xalisso.service.mapper;

import com.samatontine.xalisso.domain.Kyc;
import com.samatontine.xalisso.features.kyc.dto.KycDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Kyc} and its DTO {@link KycDTO}.
 */
@Mapper(componentModel = "spring")
public interface KycMapper extends EntityMapper<KycDTO, Kyc> {}
