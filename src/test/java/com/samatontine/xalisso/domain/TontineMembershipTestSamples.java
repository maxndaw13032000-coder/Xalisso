package com.samatontine.xalisso.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TontineMembershipTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static TontineMembership getTontineMembershipSample1() {
        return new TontineMembership().id(1L).drawOrder(1);
    }

    public static TontineMembership getTontineMembershipSample2() {
        return new TontineMembership().id(2L).drawOrder(2);
    }

    public static TontineMembership getTontineMembershipRandomSampleGenerator() {
        return new TontineMembership().id(longCount.incrementAndGet()).drawOrder(intCount.incrementAndGet());
    }
}
