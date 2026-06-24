package com.samatontine.xalisso.features.payout.dto;

import com.samatontine.xalisso.domain.enumeration.Operator;
import com.samatontine.xalisso.domain.enumeration.Status;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.samatontine.xalisso.domain.Payout} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PayoutDTO implements Serializable {

    private Long id;

    @NotNull
    private String reference;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private Operator operator;

    @NotNull
    private Status status;

    @NotNull
    private Instant createdAt;

    private UserProfileDTO beneficiary;

    private TontineDTO tontine;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Operator getOperator() {
        return operator;
    }

    public void setOperator(Operator operator) {
        this.operator = operator;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public UserProfileDTO getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(UserProfileDTO beneficiary) {
        this.beneficiary = beneficiary;
    }

    public TontineDTO getTontine() {
        return tontine;
    }

    public void setTontine(TontineDTO tontine) {
        this.tontine = tontine;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PayoutDTO)) {
            return false;
        }

        PayoutDTO payoutDTO = (PayoutDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, payoutDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PayoutDTO{" +
            "id=" + getId() +
            ", reference='" + getReference() + "'" +
            ", amount=" + getAmount() +
            ", operator='" + getOperator() + "'" +
            ", status='" + getStatus() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", beneficiary=" + getBeneficiary() +
            ", tontine=" + getTontine() +
            "}";
    }
}
