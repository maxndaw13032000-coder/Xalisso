package com.samatontine.xalisso.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Kyc.
 */
@Entity
@Table(name = "kyc")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Kyc implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "id_card_number", nullable = false)
    private String idCardNumber;

    @Lob
    @Column(name = "id_card_recto", nullable = false)
    private byte[] idCardRecto;

    @NotNull
    @Column(name = "id_card_recto_content_type", nullable = false)
    private String idCardRectoContentType;

    @Lob
    @Column(name = "id_card_verso", nullable = false)
    private byte[] idCardVerso;

    @NotNull
    @Column(name = "id_card_verso_content_type", nullable = false)
    private String idCardVersoContentType;

    @JsonIgnoreProperties(value = { "user", "kyc", "otps", "tontines", "notifications" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "kyc")
    private UserProfile userProfile;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Kyc id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdCardNumber() {
        return this.idCardNumber;
    }

    public Kyc idCardNumber(String idCardNumber) {
        this.setIdCardNumber(idCardNumber);
        return this;
    }

    public void setIdCardNumber(String idCardNumber) {
        this.idCardNumber = idCardNumber;
    }

    public byte[] getIdCardRecto() {
        return this.idCardRecto;
    }

    public Kyc idCardRecto(byte[] idCardRecto) {
        this.setIdCardRecto(idCardRecto);
        return this;
    }

    public void setIdCardRecto(byte[] idCardRecto) {
        this.idCardRecto = idCardRecto;
    }

    public String getIdCardRectoContentType() {
        return this.idCardRectoContentType;
    }

    public Kyc idCardRectoContentType(String idCardRectoContentType) {
        this.idCardRectoContentType = idCardRectoContentType;
        return this;
    }

    public void setIdCardRectoContentType(String idCardRectoContentType) {
        this.idCardRectoContentType = idCardRectoContentType;
    }

    public byte[] getIdCardVerso() {
        return this.idCardVerso;
    }

    public Kyc idCardVerso(byte[] idCardVerso) {
        this.setIdCardVerso(idCardVerso);
        return this;
    }

    public void setIdCardVerso(byte[] idCardVerso) {
        this.idCardVerso = idCardVerso;
    }

    public String getIdCardVersoContentType() {
        return this.idCardVersoContentType;
    }

    public Kyc idCardVersoContentType(String idCardVersoContentType) {
        this.idCardVersoContentType = idCardVersoContentType;
        return this;
    }

    public void setIdCardVersoContentType(String idCardVersoContentType) {
        this.idCardVersoContentType = idCardVersoContentType;
    }

    public UserProfile getUserProfile() {
        return this.userProfile;
    }

    public void setUserProfile(UserProfile userProfile) {
        if (this.userProfile != null) {
            this.userProfile.setKyc(null);
        }
        if (userProfile != null) {
            userProfile.setKyc(this);
        }
        this.userProfile = userProfile;
    }

    public Kyc userProfile(UserProfile userProfile) {
        this.setUserProfile(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Kyc)) {
            return false;
        }
        return getId() != null && getId().equals(((Kyc) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Kyc{" +
            "id=" + getId() +
            ", idCardNumber='" + getIdCardNumber() + "'" +
            ", idCardRecto='" + getIdCardRecto() + "'" +
            ", idCardRectoContentType='" + getIdCardRectoContentType() + "'" +
            ", idCardVerso='" + getIdCardVerso() + "'" +
            ", idCardVersoContentType='" + getIdCardVersoContentType() + "'" +
            "}";
    }
}
