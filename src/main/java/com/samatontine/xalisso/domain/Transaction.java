package com.samatontine.xalisso.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.samatontine.xalisso.domain.enumeration.Operator;
import com.samatontine.xalisso.domain.enumeration.Status;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Transaction.
 */
@Entity
@Table(name = "transaction")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Transaction implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "reference", nullable = false)
    private String reference;

    @NotNull
    @Column(name = "contribution_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal contributionAmount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "operator", nullable = false)
    private Operator operator;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "provider_payment_id")
    private String providerPaymentId;

    @Column(name = "webhook_event_id")
    private String webhookEventId;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "receipt_number")
    private String receiptNumber;

    @Column(name = "receipt_content", length = 10000)
    private String receiptContent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "kyc", "otps", "tontines", "notifications" }, allowSetters = true)
    private UserProfile sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "kyc", "otps", "tontines", "notifications" }, allowSetters = true)
    private UserProfile receiver;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_transaction__tontine",
        joinColumns = @JoinColumn(name = "transaction_id"),
        inverseJoinColumns = @JoinColumn(name = "tontine_id")
    )
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "userProfiles", "transactions" }, allowSetters = true)
    private Set<Tontine> tontines = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Transaction id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return this.reference;
    }

    public Transaction reference(String reference) {
        this.setReference(reference);
        return this;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public BigDecimal getContributionAmount() {
        return this.contributionAmount;
    }

    public Transaction contributionAmount(BigDecimal contributionAmount) {
        this.setContributionAmount(contributionAmount);
        return this;
    }

    public void setContributionAmount(BigDecimal contributionAmount) {
        this.contributionAmount = contributionAmount;
    }

    public Operator getOperator() {
        return this.operator;
    }

    public Transaction operator(Operator operator) {
        this.setOperator(operator);
        return this;
    }

    public void setOperator(Operator operator) {
        this.operator = operator;
    }

    public Status getStatus() {
        return this.status;
    }

    public Transaction status(Status status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public Transaction createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getProviderPaymentId() {
        return this.providerPaymentId;
    }

    public Transaction providerPaymentId(String providerPaymentId) {
        this.setProviderPaymentId(providerPaymentId);
        return this;
    }

    public void setProviderPaymentId(String providerPaymentId) {
        this.providerPaymentId = providerPaymentId;
    }

    public String getWebhookEventId() {
        return this.webhookEventId;
    }

    public Transaction webhookEventId(String webhookEventId) {
        this.setWebhookEventId(webhookEventId);
        return this;
    }

    public void setWebhookEventId(String webhookEventId) {
        this.webhookEventId = webhookEventId;
    }

    public Instant getPaidAt() {
        return this.paidAt;
    }

    public Transaction paidAt(Instant paidAt) {
        this.setPaidAt(paidAt);
        return this;
    }

    public void setPaidAt(Instant paidAt) {
        this.paidAt = paidAt;
    }

    public String getReceiptNumber() {
        return this.receiptNumber;
    }

    public Transaction receiptNumber(String receiptNumber) {
        this.setReceiptNumber(receiptNumber);
        return this;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public String getReceiptContent() {
        return this.receiptContent;
    }

    public Transaction receiptContent(String receiptContent) {
        this.setReceiptContent(receiptContent);
        return this;
    }

    public void setReceiptContent(String receiptContent) {
        this.receiptContent = receiptContent;
    }

    public UserProfile getSender() {
        return this.sender;
    }

    public void setSender(UserProfile userProfile) {
        this.sender = userProfile;
    }

    public Transaction sender(UserProfile userProfile) {
        this.setSender(userProfile);
        return this;
    }

    public UserProfile getReceiver() {
        return this.receiver;
    }

    public void setReceiver(UserProfile userProfile) {
        this.receiver = userProfile;
    }

    public Transaction receiver(UserProfile userProfile) {
        this.setReceiver(userProfile);
        return this;
    }

    public Set<Tontine> getTontines() {
        return this.tontines;
    }

    public void setTontines(Set<Tontine> tontines) {
        this.tontines = tontines;
    }

    public Transaction tontines(Set<Tontine> tontines) {
        this.setTontines(tontines);
        return this;
    }

    public Transaction addTontine(Tontine tontine) {
        this.tontines.add(tontine);
        return this;
    }

    public Transaction removeTontine(Tontine tontine) {
        this.tontines.remove(tontine);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Transaction)) {
            return false;
        }
        return getId() != null && getId().equals(((Transaction) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Transaction{" +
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
            "}";
    }
}
