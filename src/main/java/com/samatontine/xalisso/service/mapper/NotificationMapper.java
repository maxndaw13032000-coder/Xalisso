package com.samatontine.xalisso.service.mapper;

import com.samatontine.xalisso.domain.Notification;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.features.notification.dto.NotificationDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Notification} and its DTO {@link NotificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface NotificationMapper extends EntityMapper<NotificationDTO, Notification> {
    @Mapping(target = "users", source = "users", qualifiedByName = "userProfileIdSet")
    NotificationDTO toDto(Notification s);

    @Mapping(target = "removeUser", ignore = true)
    Notification toEntity(NotificationDTO notificationDTO);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("userProfileIdSet")
    default Set<UserProfileDTO> toDtoUserProfileIdSet(Set<UserProfile> userProfile) {
        return userProfile.stream().map(this::toDtoUserProfileId).collect(Collectors.toSet());
    }
}
