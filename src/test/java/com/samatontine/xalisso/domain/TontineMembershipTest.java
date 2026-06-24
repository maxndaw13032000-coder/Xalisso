package com.samatontine.xalisso.domain;

import static com.samatontine.xalisso.domain.TontineMembershipTestSamples.*;
import static com.samatontine.xalisso.domain.TontineTestSamples.*;
import static com.samatontine.xalisso.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TontineMembershipTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TontineMembership.class);
        TontineMembership tontineMembership1 = getTontineMembershipSample1();
        TontineMembership tontineMembership2 = new TontineMembership();
        assertThat(tontineMembership1).isNotEqualTo(tontineMembership2);

        tontineMembership2.setId(tontineMembership1.getId());
        assertThat(tontineMembership1).isEqualTo(tontineMembership2);

        tontineMembership2 = getTontineMembershipSample2();
        assertThat(tontineMembership1).isNotEqualTo(tontineMembership2);
    }

    @Test
    void userTest() {
        TontineMembership tontineMembership = getTontineMembershipRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        tontineMembership.setUser(userProfileBack);
        assertThat(tontineMembership.getUser()).isEqualTo(userProfileBack);

        tontineMembership.user(null);
        assertThat(tontineMembership.getUser()).isNull();
    }

    @Test
    void tontineTest() {
        TontineMembership tontineMembership = getTontineMembershipRandomSampleGenerator();
        Tontine tontineBack = getTontineRandomSampleGenerator();

        tontineMembership.setTontine(tontineBack);
        assertThat(tontineMembership.getTontine()).isEqualTo(tontineBack);

        tontineMembership.tontine(null);
        assertThat(tontineMembership.getTontine()).isNull();
    }
}
