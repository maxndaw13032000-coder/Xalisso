package com.samatontine.xalisso.domain;

import static com.samatontine.xalisso.domain.PayoutTestSamples.*;
import static com.samatontine.xalisso.domain.TontineTestSamples.*;
import static com.samatontine.xalisso.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PayoutTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Payout.class);
        Payout payout1 = getPayoutSample1();
        Payout payout2 = new Payout();
        assertThat(payout1).isNotEqualTo(payout2);

        payout2.setId(payout1.getId());
        assertThat(payout1).isEqualTo(payout2);

        payout2 = getPayoutSample2();
        assertThat(payout1).isNotEqualTo(payout2);
    }

    @Test
    void beneficiaryTest() {
        Payout payout = getPayoutRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        payout.setBeneficiary(userProfileBack);
        assertThat(payout.getBeneficiary()).isEqualTo(userProfileBack);

        payout.beneficiary(null);
        assertThat(payout.getBeneficiary()).isNull();
    }

    @Test
    void tontineTest() {
        Payout payout = getPayoutRandomSampleGenerator();
        Tontine tontineBack = getTontineRandomSampleGenerator();

        payout.setTontine(tontineBack);
        assertThat(payout.getTontine()).isEqualTo(tontineBack);

        payout.tontine(null);
        assertThat(payout.getTontine()).isNull();
    }
}
