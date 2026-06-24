package com.samatontine.xalisso.features.membership.dto;

import com.samatontine.xalisso.features.tontine.dto.TontineDTO;
import com.samatontine.xalisso.features.user_profile.dto.UserProfileDTO;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.samatontine.xalisso.domain.TontineMembership} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TontineMembershipDTO implements Serializable {

    private Long id;

    private Integer drawOrder;

    private Instant joinedAt;

    private UserProfileDTO user;

    private TontineDTO tontine;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getDrawOrder() {
        return drawOrder;
    }

    public void setDrawOrder(Integer drawOrder) {
        this.drawOrder = drawOrder;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(Instant joinedAt) {
        this.joinedAt = joinedAt;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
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
        if (!(o instanceof TontineMembershipDTO)) {
            return false;
        }

        TontineMembershipDTO tontineMembershipDTO = (TontineMembershipDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tontineMembershipDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TontineMembershipDTO{" +
            "id=" + getId() +
            ", drawOrder=" + getDrawOrder() +
            ", joinedAt='" + getJoinedAt() + "'" +
            ", user=" + getUser() +
            ", tontine=" + getTontine() +
            "}";
    }
}
