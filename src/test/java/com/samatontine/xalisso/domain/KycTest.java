package com.samatontine.xalisso.domain;

import static com.samatontine.xalisso.domain.KycTestSamples.*;
import static com.samatontine.xalisso.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class KycTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Kyc.class);
        Kyc kyc1 = getKycSample1();
        Kyc kyc2 = new Kyc();
        assertThat(kyc1).isNotEqualTo(kyc2);

        kyc2.setId(kyc1.getId());
        assertThat(kyc1).isEqualTo(kyc2);

        kyc2 = getKycSample2();
        assertThat(kyc1).isNotEqualTo(kyc2);
    }

    @Test
    void userProfileTest() {
        Kyc kyc = getKycRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        kyc.setUserProfile(userProfileBack);
        assertThat(kyc.getUserProfile()).isEqualTo(userProfileBack);
        assertThat(userProfileBack.getKyc()).isEqualTo(kyc);

        kyc.userProfile(null);
        assertThat(kyc.getUserProfile()).isNull();
        assertThat(userProfileBack.getKyc()).isNull();
    }
}
