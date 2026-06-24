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
 * Mapper for the entity {@link Transaction} and its DTO {@link TransactionDTO}.
 */
@Mapper(componentModel = "spring")
public interface TransactionMapper extends EntityMapper<TransactionDTO, Transaction> {
    @Mapping(target = "sender", source = "sender", qualifiedByName = "userProfileId")
    @Mapping(target = "receiver", source = "receiver", qualifiedByName = "userProfileId")
    @Mapping(target = "tontines", source = "tontines", qualifiedByName = "tontineIdSet")
    TransactionDTO toDto(Transaction s);

    @Mapping(target = "removeTontine", ignore = true)
    Transaction toEntity(TransactionDTO transactionDTO);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("tontineId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TontineDTO toDtoTontineId(Tontine tontine);

    @Named("tontineIdSet")
    default Set<TontineDTO> toDtoTontineIdSet(Set<Tontine> tontine) {
        return tontine.stream().map(this::toDtoTontineId).collect(Collectors.toSet());
    }
}
