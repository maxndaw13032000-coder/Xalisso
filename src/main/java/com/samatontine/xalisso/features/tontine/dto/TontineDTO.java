package com.samatontine.xalisso.features.tontine.dto;

import com.samatontine.xalisso.domain.enumeration.Frequency;
import com.samatontine.xalisso.features.transaction.dto.TransactionDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.samatontine.xalisso.domain.Tontine} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TontineDTO implements Serializable {

    private Long id;

    @NotNull
    private String name;

    @NotNull
    private BigDecimal jackpot;

    @NotNull
    private BigDecimal contributionAmount;

    private String description;

    @NotNull
    private Integer maxMembers;

    @NotNull
    private Frequency frequency;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    @NotNull
    private Set<UserProfileDTO> userProfiles = new HashSet<>();

    private Set<TransactionDTO> transactions = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getJackpot() {
        return jackpot;
    }

    public void setJackpot(BigDecimal jackpot) {
        this.jackpot = jackpot;
    }

    public BigDecimal getContributionAmount() {
        return contributionAmount;
    }

    public void setContributionAmount(BigDecimal contributionAmount) {
        this.contributionAmount = contributionAmount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getMaxMembers() {
        return maxMembers;
    }

    public void setMaxMembers(Integer maxMembers) {
        this.maxMembers = maxMembers;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Set<UserProfileDTO> getUserProfiles() {
        return userProfiles;
    }

    public void setUserProfiles(Set<UserProfileDTO> userProfiles) {
        this.userProfiles = userProfiles;
    }

    public Set<TransactionDTO> getTransactions() {
        return transactions;
    }

    public void setTransactions(Set<TransactionDTO> transactions) {
        this.transactions = transactions;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TontineDTO)) {
            return false;
        }

        TontineDTO tontineDTO = (TontineDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tontineDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TontineDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", jackpot=" + getJackpot() +
            ", contributionAmount=" + getContributionAmount() +
            ", description='" + getDescription() + "'" +
            ", maxMembers=" + getMaxMembers() +
            ", frequency='" + getFrequency() + "'" +
            ", startDate='" + getStartDate() + "'" +
            ", endDate='" + getEndDate() + "'" +
            ", userProfiles=" + getUserProfiles() +
            ", transactions=" + getTransactions() +
            "}";
    }
}
