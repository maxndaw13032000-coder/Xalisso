package com.samatontine.xalisso.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.samatontine.xalisso.domain.enumeration.Frequency;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Tontine.
 */
@Entity
@Table(name = "tontine")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Tontine implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Column(name = "jackpot", precision = 21, scale = 2, nullable = false)
    private BigDecimal jackpot;

    @NotNull
    @Column(name = "contribution_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal contributionAmount;

    @Column(name = "description")
    private String description;

    @NotNull
    @Column(name = "max_members", nullable = false)
    private Integer maxMembers;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false)
    private Frequency frequency;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_tontine__user_profile",
        joinColumns = @JoinColumn(name = "tontine_id"),
        inverseJoinColumns = @JoinColumn(name = "user_profile_id")
    )
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @NotNull
    @JsonIgnoreProperties(value = { "user", "kyc", "otps", "tontines", "notifications" }, allowSetters = true)
    private Set<UserProfile> userProfiles = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "tontines")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "sender", "receiver", "tontines" }, allowSetters = true)
    private Set<Transaction> transactions = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Tontine id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Tontine name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getJackpot() {
        return this.jackpot;
    }

    public Tontine jackpot(BigDecimal jackpot) {
        this.setJackpot(jackpot);
        return this;
    }

    public void setJackpot(BigDecimal jackpot) {
        this.jackpot = jackpot;
    }

    public BigDecimal getContributionAmount() {
        return this.contributionAmount;
    }

    public Tontine contributionAmount(BigDecimal contributionAmount) {
        this.setContributionAmount(contributionAmount);
        return this;
    }

    public void setContributionAmount(BigDecimal contributionAmount) {
        this.contributionAmount = contributionAmount;
    }

    public String getDescription() {
        return this.description;
    }

    public Tontine description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getMaxMembers() {
        return this.maxMembers;
    }

    public Tontine maxMembers(Integer maxMembers) {
        this.setMaxMembers(maxMembers);
        return this;
    }

    public void setMaxMembers(Integer maxMembers) {
        this.maxMembers = maxMembers;
    }

    public Frequency getFrequency() {
        return this.frequency;
    }

    public Tontine frequency(Frequency frequency) {
        this.setFrequency(frequency);
        return this;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public Tontine startDate(LocalDate startDate) {
        this.setStartDate(startDate);
        return this;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return this.endDate;
    }

    public Tontine endDate(LocalDate endDate) {
        this.setEndDate(endDate);
        return this;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Set<UserProfile> getUserProfiles() {
        return this.userProfiles;
    }

    public void setUserProfiles(Set<UserProfile> userProfiles) {
        this.userProfiles = userProfiles;
    }

    public Tontine userProfiles(Set<UserProfile> userProfiles) {
        this.setUserProfiles(userProfiles);
        return this;
    }

    public Tontine addUserProfile(UserProfile userProfile) {
        this.userProfiles.add(userProfile);
        return this;
    }

    public Tontine removeUserProfile(UserProfile userProfile) {
        this.userProfiles.remove(userProfile);
        return this;
    }

    public Set<Transaction> getTransactions() {
        return this.transactions;
    }

    public void setTransactions(Set<Transaction> transactions) {
        if (this.transactions != null) {
            this.transactions.forEach(i -> i.removeTontine(this));
        }
        if (transactions != null) {
            transactions.forEach(i -> i.addTontine(this));
        }
        this.transactions = transactions;
    }

    public Tontine transactions(Set<Transaction> transactions) {
        this.setTransactions(transactions);
        return this;
    }

    public Tontine addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
        transaction.getTontines().add(this);
        return this;
    }

    public Tontine removeTransaction(Transaction transaction) {
        this.transactions.remove(transaction);
        transaction.getTontines().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tontine)) {
            return false;
        }
        return getId() != null && getId().equals(((Tontine) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Tontine{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", jackpot=" + getJackpot() +
            ", contributionAmount=" + getContributionAmount() +
            ", description='" + getDescription() + "'" +
            ", maxMembers=" + getMaxMembers() +
            ", frequency='" + getFrequency() + "'" +
            ", startDate='" + getStartDate() + "'" +
            ", endDate='" + getEndDate() + "'" +
            "}";
    }
}
