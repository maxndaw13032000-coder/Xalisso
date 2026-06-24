package com.samatontine.xalisso.service.mapper;

import com.samatontine.xalisso.domain.Otp;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.features.authentication.dto.OtpDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Otp} and its DTO {@link OtpDTO}.
 */
@Mapper(componentModel = "spring")
public interface OtpMapper extends EntityMapper<OtpDTO, Otp> {
    @Mapping(target = "userProfile", source = "userProfile", qualifiedByName = "userProfileId")
    OtpDTO toDto(Otp s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
