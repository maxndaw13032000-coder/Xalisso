package com.samatontine.xalisso.features.kyc.dto;

import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.samatontine.xalisso.domain.Kyc} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class KycDTO implements Serializable {

    private Long id;

    @NotNull
    private String idCardNumber;

    @Lob
    private byte[] idCardRecto;

    private String idCardRectoContentType;

    @Lob
    private byte[] idCardVerso;

    private String idCardVersoContentType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdCardNumber() {
        return idCardNumber;
    }

    public void setIdCardNumber(String idCardNumber) {
        this.idCardNumber = idCardNumber;
    }

    public byte[] getIdCardRecto() {
        return idCardRecto;
    }

    public void setIdCardRecto(byte[] idCardRecto) {
        this.idCardRecto = idCardRecto;
    }

    public String getIdCardRectoContentType() {
        return idCardRectoContentType;
    }

    public void setIdCardRectoContentType(String idCardRectoContentType) {
        this.idCardRectoContentType = idCardRectoContentType;
    }

    public byte[] getIdCardVerso() {
        return idCardVerso;
    }

    public void setIdCardVerso(byte[] idCardVerso) {
        this.idCardVerso = idCardVerso;
    }

    public String getIdCardVersoContentType() {
        return idCardVersoContentType;
    }

    public void setIdCardVersoContentType(String idCardVersoContentType) {
        this.idCardVersoContentType = idCardVersoContentType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KycDTO)) {
            return false;
        }

        KycDTO kycDTO = (KycDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, kycDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "KycDTO{" +
            "id=" + getId() +
            ", idCardNumber='" + getIdCardNumber() + "'" +
            ", idCardRecto='" + getIdCardRecto() + "'" +
            ", idCardVerso='" + getIdCardVerso() + "'" +
            "}";
    }
}
