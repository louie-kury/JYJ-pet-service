package com.louiekury.pet.vaccination;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.global.security.AuthenticatedMember;
import com.louiekury.pet.global.web.exception.GlobalExceptionHandler;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import com.louiekury.pet.vaccination.adapter.in.web.ListVaccinationsController;
import com.louiekury.pet.vaccination.adapter.in.web.ListVaccinationsWebAdapter;
import com.louiekury.pet.vaccination.application.service.ListVaccinationsService;
import com.louiekury.pet.vaccination.application.port.out.ListVaccinationsPort;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccinationSummary;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccinationPage;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ListVaccinationsServiceTest {
    private final ListVaccinationsPort port = mock(ListVaccinationsPort.class);
    private final ListVaccinationsService service = new ListVaccinationsService(port);

    private VaccinationSummary item(String id, String date) {
        return VaccinationSummary.of(
            id,
            "v",
            "광견병",
            LocalDate.parse(date),
            null
        );
    }

    @Test
    void scrollsStablePagesAndEnds() {
        when(port.findOwned("pet", "owner", 0, 2)).thenReturn(Optional.of(VaccinationPage.of(
            List.of(item("c", "2025-01-01"), item("a", "2024-01-01")),
            0, 2, 3, 2, true
        )));
        when(port.findOwned("pet", "owner", 1, 2)).thenReturn(Optional.of(VaccinationPage.of(
            List.of(item("b", "2024-01-01")),
            1, 2, 3, 2, false
        )));
        when(port.findOwned("pet", "owner", Integer.MAX_VALUE, 2)).thenReturn(Optional.of(VaccinationPage.of(
            List.of(), Integer.MAX_VALUE, 2, 3, 2, false
        )));
        var first = service.getVaccinations("pet", "owner", 0, 2);
        assertThat(first.getContent())
            .extracting(VaccinationSummary::getVaccinationId)
            .containsExactly("c", "a");
        assertThat(first.getTotalElements()).isEqualTo(3);
        assertThat(first.getTotalPages()).isEqualTo(2);
        assertThat(first.isHasNext()).isTrue();
        var last = service.getVaccinations("pet", "owner", 1, 2);
        assertThat(last.getContent())
            .extracting(VaccinationSummary::getVaccinationId)
            .containsExactly("b");
        assertThat(last.isHasNext()).isFalse();
        assertThat(service.getVaccinations("pet", "owner", Integer.MAX_VALUE, 2).getContent()).isEmpty();
    }

    @Test
    void emptyAndMissingPetsAreDifferent() {
        when(port.findOwned("pet", "owner", 0, 4)).thenReturn(Optional.of(VaccinationPage.of(
            List.of(), 0, 4, 0, 0, false
        )));
        assertThat(service.getVaccinations("pet", "owner", 0, 4).getTotalPages()).isZero();
        assertThatThrownBy(() -> service.getVaccinations("pet", "other", 0, 4))
            .isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND));
    }

    @Test
    void rejectsInvalidPageAndSize() {
        for (int[] input : List.of(new int[]{-1, 4}, new int[]{0, 0}, new int[]{0, 101})) {
            assertThatThrownBy(() -> service.getVaccinations("pet", "owner", input[0], input[1]))
                .isInstanceOfSatisfying(BusinessException.class,
                    e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
        }
        verifyNoInteractions(port);
    }

    @Test
    void webAuthenticatesAndReturnsScrollMetadata() throws Exception {
        var auth = mock(AuthenticatedMember.class);
        when(auth.require(null, null)).thenThrow(new BusinessException(ErrorCode.UNAUTHORIZED));
        when(auth.require("test-account", "valid")).thenReturn("owner");
        when(port.findOwned("pet", "owner", 0, 1)).thenReturn(Optional.of(VaccinationPage.of(
            List.of(item("a", "2024-01-01")), 0, 1, 2, 2, true
        )));
        var mvc = MockMvcBuilders.standaloneSetup(new ListVaccinationsController(new ListVaccinationsWebAdapter(service)))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        mvc.perform(get("/api/pets/pet/vaccinations"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/pets/pet/vaccinations")
                .header("X-Account-Id", "test-account").header("X-Internal-Token", "valid")
                .param("size", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.content[0].vaccinationId").value("a"))
            .andExpect(jsonPath("$.data.content[0].vaccineName.vaccineNameId").value("v"))
            .andExpect(jsonPath("$.data.content[0].vaccineName.name").value("광견병"))
            .andExpect(jsonPath("$.data.content[0].vaccinatedOn").value("2024-01-01"))
            .andExpect(jsonPath("$.data.hasNext").value(true));
        mvc.perform(get("/api/pets/pet/vaccinations")
                .header("X-Account-Id", "test-account").header("X-Internal-Token", "valid")
                .param("size", "0"))
            .andExpect(status().isBadRequest());
    }
}
