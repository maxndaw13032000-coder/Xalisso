package com.samatontine.xalisso.domain;

import static com.samatontine.xalisso.domain.KycTestSamples.*;
import static com.samatontine.xalisso.domain.NotificationTestSamples.*;
import static com.samatontine.xalisso.domain.OtpTestSamples.*;
import static com.samatontine.xalisso.domain.TontineTestSamples.*;
import static com.samatontine.xalisso.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UserProfileTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserProfile.class);
        UserProfile userProfile1 = getUserProfileSample1();
        UserProfile userProfile2 = new UserProfile();
        assertThat(userProfile1).isNotEqualTo(userProfile2);

        userProfile2.setId(userProfile1.getId());
        assertThat(userProfile1).isEqualTo(userProfile2);

        userProfile2 = getUserProfileSample2();
        assertThat(userProfile1).isNotEqualTo(userProfile2);
    }

    @Test
    void kycTest() {
        UserProfile userProfile = getUserProfileRandomSampleGenerator();
        Kyc kycBack = getKycRandomSampleGenerator();

        userProfile.setKyc(kycBack);
        assertThat(userProfile.getKyc()).isEqualTo(kycBack);

        userProfile.kyc(null);
        assertThat(userProfile.getKyc()).isNull();
    }

    @Test
    void otpTest() {
        UserProfile userProfile = getUserProfileRandomSampleGenerator();
        Otp otpBack = getOtpRandomSampleGenerator();

        userProfile.addOtp(otpBack);
        assertThat(userProfile.getOtps()).containsOnly(otpBack);
        assertThat(otpBack.getUserProfile()).isEqualTo(userProfile);

        userProfile.removeOtp(otpBack);
        assertThat(userProfile.getOtps()).doesNotContain(otpBack);
        assertThat(otpBack.getUserProfile()).isNull();

        userProfile.otps(new HashSet<>(Set.of(otpBack)));
        assertThat(userProfile.getOtps()).containsOnly(otpBack);
        assertThat(otpBack.getUserProfile()).isEqualTo(userProfile);

        userProfile.setOtps(new HashSet<>());
        assertThat(userProfile.getOtps()).doesNotContain(otpBack);
        assertThat(otpBack.getUserProfile()).isNull();
    }

    @Test
    void tontineTest() {
        UserProfile userProfile = getUserProfileRandomSampleGenerator();
        Tontine tontineBack = getTontineRandomSampleGenerator();

        userProfile.addTontine(tontineBack);
        assertThat(userProfile.getTontines()).containsOnly(tontineBack);
        assertThat(tontineBack.getUserProfiles()).containsOnly(userProfile);

        userProfile.removeTontine(tontineBack);
        assertThat(userProfile.getTontines()).doesNotContain(tontineBack);
        assertThat(tontineBack.getUserProfiles()).doesNotContain(userProfile);

        userProfile.tontines(new HashSet<>(Set.of(tontineBack)));
        assertThat(userProfile.getTontines()).containsOnly(tontineBack);
        assertThat(tontineBack.getUserProfiles()).containsOnly(userProfile);

        userProfile.setTontines(new HashSet<>());
        assertThat(userProfile.getTontines()).doesNotContain(tontineBack);
        assertThat(tontineBack.getUserProfiles()).doesNotContain(userProfile);
    }

    @Test
    void notificationTest() {
        UserProfile userProfile = getUserProfileRandomSampleGenerator();
        Notification notificationBack = getNotificationRandomSampleGenerator();

        userProfile.addNotification(notificationBack);
        assertThat(userProfile.getNotifications()).containsOnly(notificationBack);
        assertThat(notificationBack.getUsers()).containsOnly(userProfile);

        userProfile.removeNotification(notificationBack);
        assertThat(userProfile.getNotifications()).doesNotContain(notificationBack);
        assertThat(notificationBack.getUsers()).doesNotContain(userProfile);

        userProfile.notifications(new HashSet<>(Set.of(notificationBack)));
        assertThat(userProfile.getNotifications()).containsOnly(notificationBack);
        assertThat(notificationBack.getUsers()).containsOnly(userProfile);

        userProfile.setNotifications(new HashSet<>());
        assertThat(userProfile.getNotifications()).doesNotContain(notificationBack);
        assertThat(notificationBack.getUsers()).doesNotContain(userProfile);
    }
}
