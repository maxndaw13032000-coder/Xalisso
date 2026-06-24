package com.samatontine.xalisso.service.mapper;

import com.samatontine.xalisso.domain.Tontine;
import com.samatontine.xalisso.domain.Transaction;
import com.samatontine.xalisso.domain.UserProfile;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.transaction.dto.TransactionDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Tontine} and its DTO {@link TontineDTO}.
 */
@Mapper(componentModel = "spring")
public interface TontineMapper extends EntityMapper<TontineDTO, Tontine> {
    @Mapping(target = "userProfiles", source = "userProfiles", qualifiedByName = "userProfileIdSet")
    @Mapping(target = "transactions", source = "transactions", qualifiedByName = "transactionIdSet")
    TontineDTO toDto(Tontine s);

    @Mapping(target = "removeUserProfile", ignore = true)
    @Mapping(target = "transactions", ignore = true)
    @Mapping(target = "removeTransaction", ignore = true)
    Tontine toEntity(TontineDTO tontineDTO);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("userProfileIdSet")
    default Set<UserProfileDTO> toDtoUserProfileIdSet(Set<UserProfile> userProfile) {
        return userProfile.stream().map(this::toDtoUserProfileId).collect(Collectors.toSet());
    }

    @Named("transactionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TransactionDTO toDtoTransactionId(Transaction transaction);

    @Named("transactionIdSet")
    default Set<TransactionDTO> toDtoTransactionIdSet(Set<Transaction> transaction) {
        return transaction.stream().map(this::toDtoTransactionId).collect(Collectors.toSet());
    }
}
