package com.samatontine.xalisso.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A UserProfile.
 */
@Entity
@Table(name = "user_profile")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserProfile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @NotNull
    @Column(name = "indicative", nullable = false)
    private String indicative;

    @Column(name = "gender")
    private String gender;

    @NotNull
    @Column(name = "is_verify", nullable = false)
    private Boolean isVerify;

    @NotNull
    @Column(name = "is_kyc_verified", nullable = false)
    private Boolean isKycVerified;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    @NotNull
    private User user;

    @JsonIgnoreProperties(value = { "userProfile" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private Kyc kyc;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "userProfile")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "userProfile" }, allowSetters = true)
    private Set<Otp> otps = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "userProfiles")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "userProfiles", "transactions" }, allowSetters = true)
    private Set<Tontine> tontines = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "users")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "users" }, allowSetters = true)
    private Set<Notification> notifications = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public UserProfile id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }

    public UserProfile phoneNumber(String phoneNumber) {
        this.setPhoneNumber(phoneNumber);
        return this;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getIndicative() {
        return this.indicative;
    }

    public UserProfile indicative(String indicative) {
        this.setIndicative(indicative);
        return this;
    }

    public void setIndicative(String indicative) {
        this.indicative = indicative;
    }

    public String getGender() {
        return this.gender;
    }

    public UserProfile gender(String gender) {
        this.setGender(gender);
        return this;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Boolean getIsVerify() {
        return this.isVerify;
    }

    public UserProfile isVerify(Boolean isVerify) {
        this.setIsVerify(isVerify);
        return this;
    }

    public void setIsVerify(Boolean isVerify) {
        this.isVerify = isVerify;
    }

    public Boolean getIsKycVerified() {
        return this.isKycVerified;
    }

    public UserProfile isKycVerified(Boolean isKycVerified) {
        this.setIsKycVerified(isKycVerified);
        return this;
    }

    public void setIsKycVerified(Boolean isKycVerified) {
        this.isKycVerified = isKycVerified;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public UserProfile user(User user) {
        this.setUser(user);
        return this;
    }

    public Kyc getKyc() {
        return this.kyc;
    }

    public void setKyc(Kyc kyc) {
        this.kyc = kyc;
    }

    public UserProfile kyc(Kyc kyc) {
        this.setKyc(kyc);
        return this;
    }

    public Set<Otp> getOtps() {
        return this.otps;
    }

    public void setOtps(Set<Otp> otps) {
        if (this.otps != null) {
            this.otps.forEach(i -> i.setUserProfile(null));
        }
        if (otps != null) {
            otps.forEach(i -> i.setUserProfile(this));
        }
        this.otps = otps;
    }

    public UserProfile otps(Set<Otp> otps) {
        this.setOtps(otps);
        return this;
    }

    public UserProfile addOtp(Otp otp) {
        this.otps.add(otp);
        otp.setUserProfile(this);
        return this;
    }

    public UserProfile removeOtp(Otp otp) {
        this.otps.remove(otp);
        otp.setUserProfile(null);
        return this;
    }

    public Set<Tontine> getTontines() {
        return this.tontines;
    }

    public void setTontines(Set<Tontine> tontines) {
        if (this.tontines != null) {
            this.tontines.forEach(i -> i.removeUserProfile(this));
        }
        if (tontines != null) {
            tontines.forEach(i -> i.addUserProfile(this));
        }
        this.tontines = tontines;
    }

    public UserProfile tontines(Set<Tontine> tontines) {
        this.setTontines(tontines);
        return this;
    }

    public UserProfile addTontine(Tontine tontine) {
        this.tontines.add(tontine);
        tontine.getUserProfiles().add(this);
        return this;
    }

    public UserProfile removeTontine(Tontine tontine) {
        this.tontines.remove(tontine);
        tontine.getUserProfiles().remove(this);
        return this;
    }

    public Set<Notification> getNotifications() {
        return this.notifications;
    }

    public void setNotifications(Set<Notification> notifications) {
        if (this.notifications != null) {
            this.notifications.forEach(i -> i.removeUser(this));
        }
        if (notifications != null) {
            notifications.forEach(i -> i.addUser(this));
        }
        this.notifications = notifications;
    }

    public UserProfile notifications(Set<Notification> notifications) {
        this.setNotifications(notifications);
        return this;
    }

    public UserProfile addNotification(Notification notification) {
        this.notifications.add(notification);
        notification.getUsers().add(this);
        return this;
    }

    public UserProfile removeNotification(Notification notification) {
        this.notifications.remove(notification);
        notification.getUsers().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserProfile)) {
            return false;
        }
        return getId() != null && getId().equals(((UserProfile) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserProfile{" +
            "id=" + getId() +
            ", phoneNumber='" + getPhoneNumber() + "'" +
            ", indicative='" + getIndicative() + "'" +
            ", gender='" + getGender() + "'" +
            ", isVerify='" + getIsVerify() + "'" +
            ", isKycVerified='" + getIsKycVerified() + "'" +
            "}";
    }
}
