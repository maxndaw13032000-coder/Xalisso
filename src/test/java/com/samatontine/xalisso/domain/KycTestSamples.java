package com.samatontine.xalisso.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class KycTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Kyc getKycSample1() {
        return new Kyc().id(1L).idCardNumber("idCardNumber1");
    }

    public static Kyc getKycSample2() {
        return new Kyc().id(2L).idCardNumber("idCardNumber2");
    }

    public static Kyc getKycRandomSampleGenerator() {
        return new Kyc().id(longCount.incrementAndGet()).idCardNumber(UUID.randomUUID().toString());
    }
}
