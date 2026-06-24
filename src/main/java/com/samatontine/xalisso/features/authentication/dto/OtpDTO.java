package com.samatontine.xalisso.features.authentication.dto;

import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.samatontine.xalisso.domain.Otp} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OtpDTO implements Serializable {

    private Long id;

    @NotNull
    private String phoneNumber;

    @NotNull
    private String indicative;

    @NotNull
    private String code;

    @NotNull
    private Instant expirationDate;

    @NotNull
    private UserProfileDTO userProfile;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getIndicative() {
        return indicative;
    }

    public void setIndicative(String indicative) {
        this.indicative = indicative;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Instant getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(Instant expirationDate) {
        this.expirationDate = expirationDate;
    }

    public UserProfileDTO getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(UserProfileDTO userProfile) {
        this.userProfile = userProfile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OtpDTO)) {
            return false;
        }

        OtpDTO otpDTO = (OtpDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, otpDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OtpDTO{" +
            "id=" + getId() +
            ", phoneNumber='" + getPhoneNumber() + "'" +
            ", indicative='" + getIndicative() + "'" +
            ", code='" + getCode() + "'" +
            ", expirationDate='" + getExpirationDate() + "'" +
            ", userProfile=" + getUserProfile() +
            "}";
    }
}
