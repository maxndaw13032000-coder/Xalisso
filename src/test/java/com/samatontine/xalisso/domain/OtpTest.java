package com.samatontine.xalisso.domain;

import static com.samatontine.xalisso.domain.OtpTestSamples.*;
import static com.samatontine.xalisso.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OtpTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Otp.class);
        Otp otp1 = getOtpSample1();
        Otp otp2 = new Otp();
        assertThat(otp1).isNotEqualTo(otp2);

        otp2.setId(otp1.getId());
        assertThat(otp1).isEqualTo(otp2);

        otp2 = getOtpSample2();
        assertThat(otp1).isNotEqualTo(otp2);
    }

    @Test
    void userProfileTest() {
        Otp otp = getOtpRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        otp.setUserProfile(userProfileBack);
        assertThat(otp.getUserProfile()).isEqualTo(userProfileBack);

        otp.userProfile(null);
        assertThat(otp.getUserProfile()).isNull();
    }
}
