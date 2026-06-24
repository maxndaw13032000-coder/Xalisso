package com.samatontine.xalisso.features.user_profile.dto;

import com.samatontine.xalisso.features.kyc.dto.KycDTO;
import com.samatontine.xalisso.features.notification.dto.NotificationDTO;
import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.user_account.dto.UserDTO;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.samatontine.xalisso.domain.UserProfile} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserProfileDTO implements Serializable {

    private Long id;

    @NotNull
    private String phoneNumber;

    @NotNull
    private String indicative;

    private String gender;

    @NotNull
    @Size(max = 50)
    private String firstName;

    @NotNull
    @Size(max = 50)
    private String lastName;

    @NotNull
    private Boolean isVerify;

    @NotNull
    private Boolean isKycVerified;

    private UserDTO user;

    private KycDTO kyc;

    private Set<TontineDTO> tontines = new HashSet<>();

    private Set<NotificationDTO> notifications = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Boolean getIsVerify() {
        return isVerify;
    }

    public void setIsVerify(Boolean isVerify) {
        this.isVerify = isVerify;
    }

    public Boolean getIsKycVerified() {
        return isKycVerified;
    }

    public void setIsKycVerified(Boolean isKycVerified) {
        this.isKycVerified = isKycVerified;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public KycDTO getKyc() {
        return kyc;
    }

    public void setKyc(KycDTO kyc) {
        this.kyc = kyc;
    }

    public Set<TontineDTO> getTontines() {
        return tontines;
    }

    public void setTontines(Set<TontineDTO> tontines) {
        this.tontines = tontines;
    }

    public Set<NotificationDTO> getNotifications() {
        return notifications;
    }

    public void setNotifications(Set<NotificationDTO> notifications) {
        this.notifications = notifications;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserProfileDTO)) {
            return false;
        }

        UserProfileDTO userProfileDTO = (UserProfileDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, userProfileDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserProfileDTO{" +
            "id=" + getId() +
            ", phoneNumber='" + getPhoneNumber() + "'" +
            ", indicative='" + getIndicative() + "'" +
            ", gender='" + getGender() + "'" +
            ", firstName='" + getFirstName() + "'" +
            ", lastName='" + getLastName() + "'" +
            ", isVerify='" + getIsVerify() + "'" +
            ", isKycVerified='" + getIsKycVerified() + "'" +
            ", user=" + getUser() +
            ", kyc=" + getKyc() +
            ", tontines=" + getTontines() +
            ", notifications=" + getNotifications() +
            "}";
    }
}
