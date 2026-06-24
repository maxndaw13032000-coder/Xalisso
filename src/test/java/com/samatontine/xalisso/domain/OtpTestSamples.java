package com.samatontine.xalisso.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class OtpTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Otp getOtpSample1() {
        return new Otp().id(1L).phoneNumber("phoneNumber1").indicative("indicative1").code("code1");
    }

    public static Otp getOtpSample2() {
        return new Otp().id(2L).phoneNumber("phoneNumber2").indicative("indicative2").code("code2");
    }

    public static Otp getOtpRandomSampleGenerator() {
        return new Otp()
            .id(longCount.incrementAndGet())
            .phoneNumber(UUID.randomUUID().toString())
            .indicative(UUID.randomUUID().toString())
            .code(UUID.randomUUID().toString());
    }
}
