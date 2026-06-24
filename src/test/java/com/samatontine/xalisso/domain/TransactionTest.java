package com.samatontine.xalisso.domain;

import static com.samatontine.xalisso.domain.TontineTestSamples.*;
import static com.samatontine.xalisso.domain.TransactionTestSamples.*;
import static com.samatontine.xalisso.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TransactionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Transaction.class);
        Transaction transaction1 = getTransactionSample1();
        Transaction transaction2 = new Transaction();
        assertThat(transaction1).isNotEqualTo(transaction2);

        transaction2.setId(transaction1.getId());
        assertThat(transaction1).isEqualTo(transaction2);

        transaction2 = getTransactionSample2();
        assertThat(transaction1).isNotEqualTo(transaction2);
    }

    @Test
    void senderTest() {
        Transaction transaction = getTransactionRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        transaction.setSender(userProfileBack);
        assertThat(transaction.getSender()).isEqualTo(userProfileBack);

        transaction.sender(null);
        assertThat(transaction.getSender()).isNull();
    }

    @Test
    void receiverTest() {
        Transaction transaction = getTransactionRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        transaction.setReceiver(userProfileBack);
        assertThat(transaction.getReceiver()).isEqualTo(userProfileBack);

        transaction.receiver(null);
        assertThat(transaction.getReceiver()).isNull();
    }

    @Test
    void tontineTest() {
        Transaction transaction = getTransactionRandomSampleGenerator();
        Tontine tontineBack = getTontineRandomSampleGenerator();

        transaction.addTontine(tontineBack);
        assertThat(transaction.getTontines()).containsOnly(tontineBack);

        transaction.removeTontine(tontineBack);
        assertThat(transaction.getTontines()).doesNotContain(tontineBack);

        transaction.tontines(new HashSet<>(Set.of(tontineBack)));
        assertThat(transaction.getTontines()).containsOnly(tontineBack);

        transaction.setTontines(new HashSet<>());
        assertThat(transaction.getTontines()).doesNotContain(tontineBack);
    }
}
