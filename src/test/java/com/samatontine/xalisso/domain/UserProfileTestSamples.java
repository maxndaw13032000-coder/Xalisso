package com.samatontine.xalisso.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class UserProfileTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static UserProfile getUserProfileSample1() {
        return new UserProfile().id(1L).phoneNumber("phoneNumber1").indicative("indicative1").gender("gender1");
    }

    public static UserProfile getUserProfileSample2() {
        return new UserProfile().id(2L).phoneNumber("phoneNumber2").indicative("indicative2").gender("gender2");
    }

    public static UserProfile getUserProfileRandomSampleGenerator() {
        return new UserProfile()
            .id(longCount.incrementAndGet())
            .phoneNumber(UUID.randomUUID().toString())
            .indicative(UUID.randomUUID().toString())
            .gender(UUID.randomUUID().toString());
    }
}
