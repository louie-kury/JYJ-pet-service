package com.louiekury.pet.pet.adapter.in.web;

import com.louiekury.pet.global.security.AuthenticatedMember;
import com.louiekury.pet.global.web.exception.GlobalExceptionHandler;
import com.louiekury.pet.pet.application.service.UpdatePetService;
import com.louiekury.pet.pet.application.port.out.UpdatePetPort;
import com.louiekury.pet.pet.application.port.out.GetPetBreedPort;
import com.louiekury.pet.pet.application.port.out.GetPetSpeciesPort;
import com.louiekury.pet.pet.application.port.in.CreatePetUseCase;
import com.louiekury.pet.pet.application.port.in.GetPetsUseCase;
import com.louiekury.pet.pet.application.port.in.GetPetUseCase;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PetUpdateAvailabilityTest {
    @Test void authenticationPrecedesBodyParsing() throws Exception {
        var auth = mock(AuthenticatedMember.class);
        var adapter = mock(PetWebAdapter.class);
        when(auth.require(null, null)).thenThrow(new BusinessException(ErrorCode.UNAUTHORIZED));
        var mvc = MockMvcBuilders.standaloneSetup(new PetUpdateController(adapter))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(patch("/api/pets/pet-1").contentType(MediaType.APPLICATION_JSON).content("{"))
            .andExpect(status().isUnauthorized());
        verifyNoInteractions(adapter);
    }
    @Test void verifiedIdentityIsPassedToUpdate() throws Exception {
        var auth = mock(AuthenticatedMember.class);
        var adapter = mock(PetWebAdapter.class);
        when(auth.require("test-account", "valid")).thenReturn("owner-a");
        var mvc = MockMvcBuilders.standaloneSetup(new PetUpdateController(adapter))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth))
            .setMessageConverters(RequestTestConverter.create())
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(patch("/api/pets/pet-1").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid")
                .header("X-User-Id", "attacker").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"루이\"}"))
            .andExpect(status().isOk());
        verify(adapter).updatePet(eq("pet-1"), any(), eq("owner-a"));
    }
    @Test void missingStoredSpeciesReturns503AndInvalidRequestedSpeciesReturns400() throws Exception {
        var port = mock(UpdatePetPort.class);
        var species = mock(GetPetSpeciesPort.class);
        var now = Instant.parse("2026-11-26T00:00:00Z");
        var pet = new UpdatePetPort.Data("pet-1", "루이", "missing", null, null, null, null,
            "MALE", null, null, null, now, now);
        when(port.find(eq("pet-1"), anyMap(), eq("owner-a"))).thenReturn(Optional.of(pet));
        var service = new UpdatePetService(port, mock(GetPetBreedPort.class), species, Clock.systemUTC());
        var adapter = new PetWebAdapter(mock(CreatePetUseCase.class), mock(GetPetsUseCase.class), service, mock(GetPetUseCase.class));
        var mvc = MockMvcBuilders.standaloneSetup(new PetUpdateController(adapter))
            .setMessageConverters(RequestTestConverter.create()).setControllerAdvice(new GlobalExceptionHandler())
            .defaultRequest(patch("/").requestAttr(PetRegistrationAuthInterceptor.CAREGIVER_ID, "owner-a")).build();
        mvc.perform(patch("/api/pets/pet-1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"새 이름\"}"))
            .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.code").value("REFERENCE_DATA_UNAVAILABLE"));
        mvc.perform(patch("/api/pets/pet-1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"speciesId\":\"invalid\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        verify(port, never()).update(any(), anyMap(), any(), any());
    }
}
