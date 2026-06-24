package com.samatontine.xalisso.service.mapper;

import static com.samatontine.xalisso.domain.OtpAsserts.*;
import static com.samatontine.xalisso.domain.OtpTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OtpMapperTest {

    private OtpMapper otpMapper;

    @BeforeEach
    void setUp() {
        otpMapper = new OtpMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getOtpSample1();
        var actual = otpMapper.toEntity(otpMapper.toDto(expected));
        assertOtpAllPropertiesEquals(expected, actual);
    }
}
