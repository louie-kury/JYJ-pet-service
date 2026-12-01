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
import com.louiekury.pet.vaccination.application.CreateVaccinationService.VaccineName;
import com.louiekury.pet.vaccination.application.ListVaccinationsService;
import com.louiekury.pet.vaccination.application.ListVaccinationsService.ListVaccinationsPort;
import com.louiekury.pet.vaccination.application.ListVaccinationsService.Summary;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ListVaccinationsServiceTest {
    private final ListVaccinationsPort port = mock(ListVaccinationsPort.class);
    private final ListVaccinationsService service = new ListVaccinationsService(port);
    private Summary item(String id, String date) {
        return new Summary(id, new VaccineName("v", "광견병"), LocalDate.parse(date), null);
    }

    @Test void scrollsStablePagesAndEnds() {
        when(port.findOwned("pet", "owner")).thenReturn(Optional.of(List.of(
            item("b", "2024-01-01"), item("c", "2025-01-01"), item("a", "2024-01-01"))));
        var first = service.list("pet", "owner", 0, 2);
        assertThat(first.content()).extracting(Summary::vaccinationId).containsExactly("c", "a");
        assertThat(first.totalElements()).isEqualTo(3);
        assertThat(first.totalPages()).isEqualTo(2);
        assertThat(first.hasNext()).isTrue();
        var last = service.list("pet", "owner", 1, 2);
        assertThat(last.content()).extracting(Summary::vaccinationId).containsExactly("b");
        assertThat(last.hasNext()).isFalse();
        assertThat(service.list("pet", "owner", Integer.MAX_VALUE, 2).content()).isEmpty();
    }

    @Test void emptyAndMissingPetsAreDifferent() {
        when(port.findOwned("pet", "owner")).thenReturn(Optional.of(List.of()));
        assertThat(service.list("pet", "owner", 0, 4).totalPages()).isZero();
        assertThatThrownBy(() -> service.list("pet", "other", 0, 4)).isInstanceOfSatisfying(BusinessException.class,
            e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND));
    }

    @Test void rejectsInvalidPageAndSize() {
        for (int[] input : List.of(new int[]{-1, 4}, new int[]{0, 0}, new int[]{0, 101})) {
            assertThatThrownBy(() -> service.list("pet", "owner", input[0], input[1]))
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
        }
        verifyNoInteractions(port);
    }

    @Test void webAuthenticatesAndReturnsScrollMetadata() throws Exception {
        var auth = mock(AuthenticatedMember.class);
        when(auth.require(null)).thenThrow(new BusinessException(ErrorCode.UNAUTHORIZED));
        when(auth.require("Bearer valid")).thenReturn("owner");
        when(port.findOwned("pet", "owner")).thenReturn(Optional.of(List.of(item("a", "2024-01-01"), item("b", "2024-01-01"))));
        var mvc = MockMvcBuilders.standaloneSetup(new ListVaccinationsController(service))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth)).setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/pets/pet/vaccinations")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/pets/pet/vaccinations").header("Authorization", "Bearer valid").param("size", "1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].vaccinationId").value("a"))
            .andExpect(jsonPath("$.data.hasNext").value(true));
        mvc.perform(get("/api/pets/pet/vaccinations").header("Authorization", "Bearer valid").param("size", "0"))
            .andExpect(status().isBadRequest());
    }
}
