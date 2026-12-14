package com.louiekury.pet.pet.adapter.in.web;

import com.louiekury.pet.global.security.AuthenticatedMember;
import com.louiekury.pet.global.web.exception.GlobalExceptionHandler;
import com.louiekury.pet.pet.application.service.CreatePetService;
import com.louiekury.pet.pet.application.port.in.dto.PetResult;
import com.louiekury.pet.pet.application.port.in.CreatePetUseCase;
import com.louiekury.pet.pet.application.port.in.GetPetUseCase;
import com.louiekury.pet.pet.application.port.in.GetPetsUseCase;
import com.louiekury.pet.pet.application.port.in.UpdatePetUseCase;
import com.louiekury.pet.pet.application.port.out.CreatePetPort;
import com.louiekury.pet.pet.application.port.out.GetPetBreedPort;
import com.louiekury.pet.pet.domain.model.PetSpecies;
import com.louiekury.pet.pet.support.CatalogFixtures;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PetDetailWebTest {
    @Test void missingTokenIsRejectedBeforeQuery() throws Exception {
        var auth = mock(AuthenticatedMember.class);
        var detail = mock(GetPetUseCase.class);
        when(auth.require(null, null)).thenThrow(new BusinessException(ErrorCode.UNAUTHORIZED));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new PetController(new PetWebAdapter(
            mock(CreatePetUseCase.class), mock(GetPetsUseCase.class), mock(UpdatePetUseCase.class), detail)))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/pets/pet-1").header("X-User-Id", "forged"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        verifyNoInteractions(detail);
    }
    @Test void authenticatedOwnerCanReadDetail() throws Exception {
        var auth = mock(AuthenticatedMember.class);
        var detail = mock(GetPetUseCase.class);
        when(auth.require("test-account", "valid")).thenReturn("member-1");
        var now = Instant.parse("2026-11-26T00:00:00Z");
        when(detail.getPet("pet-1", "member-1")).thenReturn(PetResult.updated(
            "pet-1", "루이", new PetSpecies("dog", "강아지"), null, null, null, null,
            "MALE", true, new BigDecimal("5.2"), false, now, now, null));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new PetController(new PetWebAdapter(
            mock(CreatePetUseCase.class), mock(GetPetsUseCase.class), mock(UpdatePetUseCase.class), detail)))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/pets/pet-1").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").header("X-User-Id", "attacker"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("루이"))
            .andExpect(jsonPath("$.data.weight").value(5.2)).andExpect(jsonPath("$.data.isNeutered").value(true));
        verify(detail).getPet("pet-1", "member-1");
    }
    @Test void registrationUsesVerifiedMemberInsteadOfHeader() throws Exception {
        var auth = mock(AuthenticatedMember.class);
        var insert = mock(CreatePetPort.class);
        var service = new CreatePetService(
            mock(GetPetBreedPort.class), CatalogFixtures.species(), insert,
            Clock.fixed(Instant.parse("2026-11-26T00:00:00Z"), ZoneOffset.UTC));
        when(auth.require("test-account", "valid")).thenReturn("member-1");
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new PetController(new PetWebAdapter(
            service, mock(GetPetsUseCase.class), mock(UpdatePetUseCase.class), mock(GetPetUseCase.class))))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(MockMvcRequestBuilders.post("/api/pets")
                .header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").header("X-User-Id", "attacker")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\"}"))
            .andExpect(status().isCreated());
        verify(insert).createPet(any(), isNull(), eq("member-1"));
    }
}
