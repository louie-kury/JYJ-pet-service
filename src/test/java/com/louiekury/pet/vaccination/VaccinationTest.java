package com.louiekury.pet.vaccination;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import com.louiekury.pet.global.security.AuthenticatedMember;
import com.louiekury.pet.global.web.exception.GlobalExceptionHandler;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.adapter.in.web.VaccinationController;
import com.louiekury.pet.vaccination.application.service.CreateVaccinationService;
import com.louiekury.pet.vaccination.application.port.out.VaccinationPort;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.assertj.core.api.ThrowableAssert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class VaccinationTest {
    private final VaccinationPort port = mock(VaccinationPort.class);
    private final CreateVaccinationService service = new CreateVaccinationService(port,
        Clock.fixed(Instant.parse("2026-11-26T00:00:00Z"), ZoneOffset.UTC));
    private final CreateVaccinationService.Request request = new CreateVaccinationService.Request(
        "vaccine-1", LocalDate.parse("2026-11-01"), null, null, null, null);

    @Test void savesOwnerRecordWithNameSnapshot() {
        when(port.isOwnedPet("pet-1", "member-1")).thenReturn(true);
        when(port.findVaccineName("vaccine-1")).thenReturn(Optional.of(new VaccineName("vaccine-1", "광견병")));
        when(port.saveIfOwned(any(), eq("member-1"), isNull(), anyString())).thenReturn(true);
        var result = service.create("pet-1", "member-1", request, null);
        assertThat(result.vaccineName().name()).isEqualTo("광견병");
        assertThat(result.vaccinatedOn()).isEqualTo(LocalDate.parse("2026-11-01"));
        verify(port).saveIfOwned(result, "member-1", null, "vaccine-1");
    }
    @Test void responseTimestampMatchesMongoMillisecondPrecision() {
        var precise = new CreateVaccinationService(port, Clock.fixed(Instant.parse("2026-11-26T00:00:00.123456789Z"), ZoneOffset.UTC));
        when(port.isOwnedPet("pet-1", "member-1")).thenReturn(true);
        when(port.findVaccineName("vaccine-1")).thenReturn(Optional.of(new VaccineName("vaccine-1", "광견병")));
        when(port.saveIfOwned(any(), eq("member-1"), isNull(), anyString())).thenReturn(true);
        assertThat(precise.create("pet-1", "member-1", request, null).createdAt()).isEqualTo(Instant.parse("2026-11-26T00:00:00.123Z"));
    }
    @Test void rejectsOtherOwnerBeforeLookingUpVaccine() {
        assertCode(() -> service.create("pet-1", "other", request, null), ErrorCode.NOT_FOUND);
        verify(port, never()).findVaccineName(any());
    }
    @Test void rejectsMissingVaccineWithoutSaving() {
        when(port.isOwnedPet("pet-1", "member-1")).thenReturn(true);
        assertCode(() -> service.create("pet-1", "member-1", request, null), ErrorCode.VACCINE_NAME_NOT_FOUND);
        verify(port, never()).saveIfOwned(any(), any(), any(), any());
    }
    @Test void rejectsPetDeletedBetweenCheckAndWrite() {
        when(port.isOwnedPet("pet-1", "member-1")).thenReturn(true);
        when(port.findVaccineName(any())).thenReturn(Optional.of(new VaccineName("vaccine-1", "광견병")));
        assertCode(() -> service.create("pet-1", "member-1", request, null), ErrorCode.NOT_FOUND);
    }
    @Test void rejectsMissingRequiredFields() {
        assertCode(() -> service.create("pet-1", "member-1", new CreateVaccinationService.Request(null, LocalDate.now(), null, null, null, null), null), ErrorCode.VALIDATION_ERROR);
        assertCode(() -> service.create("pet-1", "member-1", new CreateVaccinationService.Request("v", null, null, null, null, null), null), ErrorCode.VALIDATION_ERROR);
        verifyNoInteractions(port);
    }
    @Test void webChecksIdentityAndRejectsMalformedFields() throws Exception {
        var auth = mock(AuthenticatedMember.class);
        when(auth.require(null, null)).thenThrow(new BusinessException(ErrorCode.UNAUTHORIZED));
        when(auth.require("test-account", "valid")).thenReturn("member-1");
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new VaccinationController(service))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth)).setControllerAdvice(new GlobalExceptionHandler()).build();
        String url = "/api/pets/pet-1/vaccinations";
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post(url).header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON)
            .content("{\"vaccineNameId\":\"vaccine-1\",\"vaccinatedOn\":\"bad\"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post(url).header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON)
            .content("{\"vaccineNameId\":\"vaccine-1\",\"vaccinatedOn\":\"2026-11-01\",\"doseNumber\":1.5}"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(port);
    }
    @Test void identicalRequestReplaysWhenVaccineLookupReturnsDifferentCase() {
        var request = new CreateVaccinationService.Request("V1", LocalDate.parse("2024-02-29"), null, null, null, null);
        var result = new Result("vaccination-1", "pet-1",
            new VaccineName("v1", "광견병"), request.vaccinatedOn(),
            null, null, null, null, Instant.parse("2026-11-26T00:00:00Z"), Instant.parse("2026-11-26T00:00:00Z"));
        when(port.isOwnedPet("pet-1", "member-1")).thenReturn(true);
        when(port.findRequest("pet-1", "member-1", "key")).thenReturn(Optional.of(new VaccinationPort.SavedRequest(result, "V1")));
        assertThat(service.create("pet-1", "member-1", request, "key")).isEqualTo(result);
    }

    @ParameterizedTest
    @CsvSource({
        "vaccinatedOn,+10000-01-01", "vaccinatedOn,-0001-12-31", "vaccinatedOn,2023-02-29",
        "nextVaccinationOn,+10000-01-01", "nextVaccinationOn,-0001-12-31", "nextVaccinationOn,2023-02-29"
    })
    void rejectsInvalidDateFormats(String field, String value) throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new VaccinationController(service))
            .setControllerAdvice(new GlobalExceptionHandler())
            .defaultRequest(post("/").requestAttr(PetRegistrationAuthInterceptor.CAREGIVER_ID, "member-1")).build();
        String body = field.equals("vaccinatedOn")
            ? "{\"vaccineNameId\":\"vaccine-1\",\"vaccinatedOn\":\"" + value + "\"}"
            : "{\"vaccineNameId\":\"vaccine-1\",\"vaccinatedOn\":\"2024-02-29\",\"nextVaccinationOn\":\"" + value + "\"}";
        mvc.perform(post("/api/pets/pet-1/vaccinations").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        verifyNoInteractions(port);
    }

    private static void assertCode(ThrowableAssert.ThrowingCallable call, ErrorCode code) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(code));
    }
}
