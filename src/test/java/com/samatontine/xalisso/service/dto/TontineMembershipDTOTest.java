package com.samatontine.xalisso.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.samatontine.xalisso.features.membership.dto.TontineMembershipDTO;
import com.samatontine.xalisso.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TontineMembershipDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(TontineMembershipDTO.class);
        TontineMembershipDTO tontineMembershipDTO1 = new TontineMembershipDTO();
        tontineMembershipDTO1.setId(1L);
        TontineMembershipDTO tontineMembershipDTO2 = new TontineMembershipDTO();
        assertThat(tontineMembershipDTO1).isNotEqualTo(tontineMembershipDTO2);
        tontineMembershipDTO2.setId(tontineMembershipDTO1.getId());
        assertThat(tontineMembershipDTO1).isEqualTo(tontineMembershipDTO2);
        tontineMembershipDTO2.setId(2L);
        assertThat(tontineMembershipDTO1).isNotEqualTo(tontineMembershipDTO2);
        tontineMembershipDTO1.setId(null);
        assertThat(tontineMembershipDTO1).isNotEqualTo(tontineMembershipDTO2);
    }
}
