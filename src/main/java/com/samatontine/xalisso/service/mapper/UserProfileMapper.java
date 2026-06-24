package com.samatontine.xalisso.service.mapper;

import com.samatontine.xalisso.domain.Kyc;
import com.samatontine.xalisso.domain.Notification;
import com.samatontine.xalisso.domain.Tontine;
import com.samatontine.xalisso.domain.User;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.features.kyc.dto.KycDTO;
import com.samatontine.xalisso.features.notification.dto.NotificationDTO;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.user_account.dto.UserDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserProfile} and its DTO {@link UserProfileDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserProfileMapper extends EntityMapper<UserProfileDTO, UserProfile> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userId")
    @Mapping(target = "kyc", source = "kyc", qualifiedByName = "kycId")
    @Mapping(target = "tontines", source = "tontines", qualifiedByName = "tontineIdSet")
    @Mapping(target = "notifications", source = "notifications", qualifiedByName = "notificationIdSet")
    UserProfileDTO toDto(UserProfile s);

    @Mapping(target = "tontines", ignore = true)
    @Mapping(target = "removeTontine", ignore = true)
    @Mapping(target = "notifications", ignore = true)
    @Mapping(target = "removeNotification", ignore = true)
    UserProfile toEntity(UserProfileDTO userProfileDTO);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("kycId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    KycDTO toDtoKycId(Kyc kyc);

    @Named("tontineId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TontineDTO toDtoTontineId(Tontine tontine);

    @Named("tontineIdSet")
    default Set<TontineDTO> toDtoTontineIdSet(Set<Tontine> tontine) {
        return tontine.stream().map(this::toDtoTontineId).collect(Collectors.toSet());
    }

    @Named("notificationId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    NotificationDTO toDtoNotificationId(Notification notification);

    @Named("notificationIdSet")
    default Set<NotificationDTO> toDtoNotificationIdSet(Set<Notification> notification) {
        return notification.stream().map(this::toDtoNotificationId).collect(Collectors.toSet());
    }
}
