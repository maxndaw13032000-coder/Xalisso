package com.samatontine.xalisso.features.transaction.dto;

import com.samatontine.xalisso.domain.enumeration.Operator;
import com.samatontine.xalisso.domain.enumeration.Status;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.samatontine.xalisso.domain.Transaction} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransactionDTO implements Serializable {

    private Long id;

    @NotNull
    private String reference;

    @NotNull
    private BigDecimal contributionAmount;

    @NotNull
    private Operator operator;

    @NotNull
    private Status status;

    @NotNull
    private Instant createdAt;

    private String providerPaymentId;

    private String webhookEventId;

    private Instant paidAt;

    private String receiptNumber;

    private String receiptContent;

    private UserProfileDTO sender;

    private UserProfileDTO receiver;

    private Set<TontineDTO> tontines = new HashSet<>();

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

    public BigDecimal getContributionAmount() {
        return contributionAmount;
    }

    public void setContributionAmount(BigDecimal contributionAmount) {
        this.contributionAmount = contributionAmount;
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

    public String getProviderPaymentId() {
        return providerPaymentId;
    }

    public void setProviderPaymentId(String providerPaymentId) {
        this.providerPaymentId = providerPaymentId;
    }

    public String getWebhookEventId() {
        return webhookEventId;
    }

    public void setWebhookEventId(String webhookEventId) {
        this.webhookEventId = webhookEventId;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Instant paidAt) {
        this.paidAt = paidAt;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public String getReceiptContent() {
        return receiptContent;
    }

    public void setReceiptContent(String receiptContent) {
        this.receiptContent = receiptContent;
    }

    public UserProfileDTO getSender() {
        return sender;
    }

    public void setSender(UserProfileDTO sender) {
        this.sender = sender;
    }

    public UserProfileDTO getReceiver() {
        return receiver;
    }

    public void setReceiver(UserProfileDTO receiver) {
        this.receiver = receiver;
    }

    public Set<TontineDTO> getTontines() {
        return tontines;
    }

    public void setTontines(Set<TontineDTO> tontines) {
        this.tontines = tontines;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransactionDTO)) {
            return false;
        }

        TransactionDTO transactionDTO = (TransactionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, transactionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransactionDTO{" +
            "id=" + getId() +
            ", reference='" + getReference() + "'" +
            ", contributionAmount=" + getContributionAmount() +
            ", operator='" + getOperator() + "'" +
            ", status='" + getStatus() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", providerPaymentId='" + getProviderPaymentId() + "'" +
            ", webhookEventId='" + getWebhookEventId() + "'" +
            ", paidAt='" + getPaidAt() + "'" +
            ", receiptNumber='" + getReceiptNumber() + "'" +
            ", sender=" + getSender() +
            ", receiver=" + getReceiver() +
            ", tontines=" + getTontines() +
            "}";
    }
}
