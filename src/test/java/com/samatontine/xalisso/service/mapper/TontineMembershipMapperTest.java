package com.samatontine.xalisso.service.mapper;

import static com.samatontine.xalisso.domain.TontineMembershipAsserts.*;
import static com.samatontine.xalisso.domain.TontineMembershipTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TontineMembershipMapperTest {

    private TontineMembershipMapper tontineMembershipMapper;

    @BeforeEach
    void setUp() {
        tontineMembershipMapper = new TontineMembershipMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTontineMembershipSample1();
        var actual = tontineMembershipMapper.toEntity(tontineMembershipMapper.toDto(expected));
        assertTontineMembershipAllPropertiesEquals(expected, actual);
    }
}
