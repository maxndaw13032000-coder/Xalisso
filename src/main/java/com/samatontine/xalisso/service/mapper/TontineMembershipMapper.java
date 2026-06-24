package com.samatontine.xalisso.service.mapper;

import com.samatontine.xalisso.domain.Tontine;
import com.samatontine.xalisso.domain.TontineMembership;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.features.membership.dto.TontineMembershipDTO;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TontineMembership} and its DTO {@link TontineMembershipDTO}.
 */
@Mapper(componentModel = "spring")
public interface TontineMembershipMapper extends EntityMapper<TontineMembershipDTO, TontineMembership> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "tontine", source = "tontine", qualifiedByName = "tontineId")
    TontineMembershipDTO toDto(TontineMembership s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("tontineId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TontineDTO toDtoTontineId(Tontine tontine);
}
