package com.samatontine.xalisso.domain;

import static com.samatontine.xalisso.domain.TontineTestSamples.*;
import static com.samatontine.xalisso.domain.TransactionTestSamples.*;
import static com.samatontine.xalisso.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TontineTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Tontine.class);
        Tontine tontine1 = getTontineSample1();
        Tontine tontine2 = new Tontine();
        assertThat(tontine1).isNotEqualTo(tontine2);

        tontine2.setId(tontine1.getId());
        assertThat(tontine1).isEqualTo(tontine2);

        tontine2 = getTontineSample2();
        assertThat(tontine1).isNotEqualTo(tontine2);
    }

    @Test
    void userProfileTest() {
        Tontine tontine = getTontineRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        tontine.addUserProfile(userProfileBack);
        assertThat(tontine.getUserProfiles()).containsOnly(userProfileBack);

        tontine.removeUserProfile(userProfileBack);
        assertThat(tontine.getUserProfiles()).doesNotContain(userProfileBack);

        tontine.userProfiles(new HashSet<>(Set.of(userProfileBack)));
        assertThat(tontine.getUserProfiles()).containsOnly(userProfileBack);

        tontine.setUserProfiles(new HashSet<>());
        assertThat(tontine.getUserProfiles()).doesNotContain(userProfileBack);
    }

    @Test
    void transactionTest() {
        Tontine tontine = getTontineRandomSampleGenerator();
        Transaction transactionBack = getTransactionRandomSampleGenerator();

        tontine.addTransaction(transactionBack);
        assertThat(tontine.getTransactions()).containsOnly(transactionBack);
        assertThat(transactionBack.getTontines()).containsOnly(tontine);

        tontine.removeTransaction(transactionBack);
        assertThat(tontine.getTransactions()).doesNotContain(transactionBack);
        assertThat(transactionBack.getTontines()).doesNotContain(tontine);

        tontine.transactions(new HashSet<>(Set.of(transactionBack)));
        assertThat(tontine.getTransactions()).containsOnly(transactionBack);
        assertThat(transactionBack.getTontines()).containsOnly(tontine);

        tontine.setTransactions(new HashSet<>());
        assertThat(tontine.getTransactions()).doesNotContain(transactionBack);
        assertThat(transactionBack.getTontines()).doesNotContain(tontine);
    }
}
