package com.louiekury.pet.vaccination;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.louiekury.pet.global.web.exception.GlobalExceptionHandler;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.adapter.in.web.GetVaccinationController;
import com.louiekury.pet.vaccination.adapter.in.web.GetVaccinationWebAdapter;
import com.louiekury.pet.vaccination.application.port.out.GetVaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import com.louiekury.pet.vaccination.application.service.GetVaccinationService;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class GetVaccinationTest {
    private final GetVaccinationPort port = mock(GetVaccinationPort.class);
    private final GetVaccinationService service = new GetVaccinationService(port);
    private final Result result = new Result("v1", "pet", new VaccineName("n1", "광견병"),
        LocalDate.parse("2024-01-01"), null, null, null, null,
        Instant.parse("2024-01-01T00:00:00Z"), Instant.parse("2024-01-01T00:00:00Z"));

    @Test
    void returnsOwnedRecordAndReportsMissingRecord() {
        when(port.findOwned("pet", "v1", "owner")).thenReturn(Optional.of(result));
        assertThat(service.getVaccination("pet", "v1", "owner")).isEqualTo(result);
        assertThatThrownBy(() -> service.getVaccination("pet", "other", "owner"))
            .isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND));
    }

    @Test
    void rejectsMissingIdentityBeforeQuery() {
        assertThatThrownBy(() -> service.getVaccination("pet", "v1", " "))
            .isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.UNAUTHORIZED));
        verifyNoInteractions(port);
    }

    @Test
    void returnsDetailThroughWebEndpoint() throws Exception {
        when(port.findOwned("pet", "v1", "owner")).thenReturn(Optional.of(result));
        var mvc = MockMvcBuilders.standaloneSetup(new GetVaccinationController(new GetVaccinationWebAdapter(service)))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/pets/pet/vaccinations/v1")
                .requestAttr(PetRegistrationAuthInterceptor.CAREGIVER_ID, "owner"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.vaccineName.name").value("광견병"))
            .andExpect(jsonPath("$.data.vaccinationId").value("v1"))
            .andExpect(jsonPath("$.data.petId").value("pet"))
            .andExpect(jsonPath("$.data.nextVaccinationOn").hasJsonPath())
            .andExpect(jsonPath("$.data.nextVaccinationOn").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$.data.doseNumber").hasJsonPath())
            .andExpect(jsonPath("$.data.doseNumber").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$.data.hospitalName").hasJsonPath())
            .andExpect(jsonPath("$.data.hospitalName").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$.data.memo").hasJsonPath())
            .andExpect(jsonPath("$.data.memo").value(org.hamcrest.Matchers.nullValue()));
        mvc.perform(get("/api/pets/pet/vaccinations/missing")
                .requestAttr(PetRegistrationAuthInterceptor.CAREGIVER_ID, "owner"))
            .andExpect(status().isNotFound());
    }
}
