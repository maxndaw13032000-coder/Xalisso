package com.samatontine.xalisso.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TontineTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Tontine getTontineSample1() {
        return new Tontine().id(1L).name("name1").description("description1").maxMembers(1);
    }

    public static Tontine getTontineSample2() {
        return new Tontine().id(2L).name("name2").description("description2").maxMembers(2);
    }

    public static Tontine getTontineRandomSampleGenerator() {
        return new Tontine()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString())
            .maxMembers(intCount.incrementAndGet());
    }
}
