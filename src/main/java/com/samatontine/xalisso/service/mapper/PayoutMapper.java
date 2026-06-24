package com.samatontine.xalisso.service.mapper;

import com.samatontine.xalisso.domain.Payout;
import com.samatontine.xalisso.domain.Tontine;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.features.payout.dto.PayoutDTO;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Payout} and its DTO {@link PayoutDTO}.
 */
@Mapper(componentModel = "spring")
public interface PayoutMapper extends EntityMapper<PayoutDTO, Payout> {
    @Mapping(target = "beneficiary", source = "beneficiary", qualifiedByName = "userProfileId")
    @Mapping(target = "tontine", source = "tontine", qualifiedByName = "tontineId")
    PayoutDTO toDto(Payout s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("tontineId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TontineDTO toDtoTontineId(Tontine tontine);
}
