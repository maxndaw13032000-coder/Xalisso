package com.samatontine.xalisso.domain;

import static com.samatontine.xalisso.domain.NotificationTestSamples.*;
import static com.samatontine.xalisso.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Notification.class);
        Notification notification1 = getNotificationSample1();
        Notification notification2 = new Notification();
        assertThat(notification1).isNotEqualTo(notification2);

        notification2.setId(notification1.getId());
        assertThat(notification1).isEqualTo(notification2);

        notification2 = getNotificationSample2();
        assertThat(notification1).isNotEqualTo(notification2);
    }

    @Test
    void userTest() {
        Notification notification = getNotificationRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        notification.addUser(userProfileBack);
        assertThat(notification.getUsers()).containsOnly(userProfileBack);

        notification.removeUser(userProfileBack);
        assertThat(notification.getUsers()).doesNotContain(userProfileBack);

        notification.users(new HashSet<>(Set.of(userProfileBack)));
        assertThat(notification.getUsers()).containsOnly(userProfileBack);

        notification.setUsers(new HashSet<>());
        assertThat(notification.getUsers()).doesNotContain(userProfileBack);
    }
}
