package com.louiekury.pet.vaccination;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.louiekury.pet.global.web.exception.GlobalExceptionHandler;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.adapter.in.web.DeleteVaccinationController;
import com.louiekury.pet.vaccination.adapter.in.web.DeleteVaccinationWebAdapter;
import com.louiekury.pet.vaccination.application.port.out.DeleteVaccinationPort;
import com.louiekury.pet.vaccination.application.service.DeleteVaccinationService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class DeleteVaccinationTest {
    private final DeleteVaccinationPort port = mock(DeleteVaccinationPort.class);
    private final Instant now = Instant.parse("2026-12-03T00:00:00Z");
    private final DeleteVaccinationService service = new DeleteVaccinationService(port, Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void rejectsMissingIdentityBeforeDeletion() {
        assertThatThrownBy(() -> service.delete("pet", "v1", " "))
            .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.UNAUTHORIZED));
        verifyNoInteractions(port);
    }

    @Test
    void returnsNoContentAndMissingReturns404() throws Exception {
        when(port.delete("pet", "v1", "owner", now)).thenReturn(true);
        var mvc = MockMvcBuilders.standaloneSetup(new DeleteVaccinationController(new DeleteVaccinationWebAdapter(service)))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(delete("/api/pets/pet/vaccinations/v1")
                .requestAttr(PetRegistrationAuthInterceptor.CAREGIVER_ID, "owner"))
            .andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(delete("/api/pets/pet/vaccinations/missing")
                .requestAttr(PetRegistrationAuthInterceptor.CAREGIVER_ID, "owner"))
            .andExpect(status().isNotFound());
    }
}
