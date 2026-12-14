package com.louiekury.pet.pet.adapter.in.web;

import com.louiekury.pet.global.security.AuthenticatedMember;
import com.louiekury.pet.global.web.exception.GlobalExceptionHandler;
import com.louiekury.pet.pet.application.service.CreatePetService;
import com.louiekury.pet.pet.application.port.in.GetPetUseCase;
import com.louiekury.pet.pet.application.port.in.GetPetsUseCase;
import com.louiekury.pet.pet.application.port.in.UpdatePetUseCase;
import com.louiekury.pet.pet.application.port.out.CreatePetPort;
import com.louiekury.pet.pet.application.port.out.GetPetBreedPort;
import com.louiekury.pet.pet.support.CatalogFixtures;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PetWebTest {

    private CreatePetPort insert;
    private MockMvc mvc;
    private AuthenticatedMember auth;

    @BeforeEach
    void setUp() {
        insert = mock(CreatePetPort.class);
        GetPetBreedPort breeds = mock(GetPetBreedPort.class);
        CreatePetService service = new CreatePetService(breeds, CatalogFixtures.species(), insert,
            Clock.fixed(Instant.parse("2026-11-22T15:30:00Z"), ZoneOffset.UTC));
        auth = mock(AuthenticatedMember.class);
        when(auth.require("test-account", "valid")).thenReturn("member-1");
        when(auth.require(null, null)).thenThrow(new BusinessException(ErrorCode.UNAUTHORIZED));
        when(auth.require("test-account", "invalid")).thenThrow(new BusinessException(ErrorCode.UNAUTHORIZED));
        when(auth.require("test-account", "unavailable")).thenThrow(new BusinessException(ErrorCode.AUTH_SERVICE_UNAVAILABLE));
        mvc = MockMvcBuilders.standaloneSetup(new PetController(new PetWebAdapter(service, mock(GetPetsUseCase.class), mock(UpdatePetUseCase.class), mock(GetPetUseCase.class))))
            .addInterceptors(new PetRegistrationAuthInterceptor(auth))
            .setMessageConverters(RequestTestConverter.create())
            .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    @DisplayName("종 카탈로그의 식별자와 표시 이름을 기존 응답 구조로 반환한다")
    void preservesCatResponseContract() throws Exception {
        mvc.perform(post("/api/pets").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"루이\",\"speciesId\":\"cat\",\"sex\":\"MALE\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.species.speciesId").value("cat"))
            .andExpect(jsonPath("$.data.species.name").value("고양이"))
            .andExpect(jsonPath("$.data.species.code").doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {"DOG", "CAT", "rabbit"})
    @DisplayName("API는 기준 데이터에 없는 종 식별자를 허용하지 않는다")
    void rejectsSpeciesAliases(String speciesId) throws Exception {
        mvc.perform(post("/api/pets").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"루이\",\"speciesId\":\"" + speciesId + "\",\"sex\":\"MALE\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        verifyNoInteractions(insert);
    }

    @Test
    @DisplayName("인증된 등록은 201과 상세 및 한국시간 시각을 반환한다")
    void createsWithAuthentication() throws Exception {
        var response = mvc.perform(post("/api/pets").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", "untrusted-user")
                .content("{\"name\":\"  루이  \",\"speciesId\":\"dog\",\"sex\":\"MALE\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.name").value("루이"))
            .andExpect(jsonPath("$.data.species.speciesId").value("dog"))
            .andExpect(jsonPath("$.data.species.name").value("강아지"))
            .andExpect(jsonPath("$.data.createdAt").value("2026-11-23T00:30:00+09:00"))
            .andExpect(jsonPath("$.data.updatedAt").value("2026-11-23T00:30:00+09:00"))
            .andExpect(jsonPath("$.data.caregiverId").doesNotExist())
            .andExpect(jsonPath("$.data.registration").doesNotExist())
            .andReturn().getResponse();
        assertThat(response.getHeader("Location")).startsWith("/api/pets/");
        assertThat(response.getContentAsString()).contains("\"birth\":null", "\"breed\":null",
            "\"age\":null", "\"profileMedia\":null", "\"isNeutered\":null");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"speciesId\":\"dog\",\"sex\":\"MALE\"}",
        "{\"name\":\"루이\",\"sex\":\"MALE\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"caregiverId\":\"victim\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"createdAt\":\"2020-01-01\"}",
        "{\"name\":4,\"speciesId\":\"dog\",\"sex\":\"MALE\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"weight\":\"5.1\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"isNeutered\":\"false\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"basicVaccinationCompleted\":1}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"birth\":[2024,2,29]}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"birth\":\"2024-02-29T12:30:00\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"birth\":\"2023-02-29\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"birth\":\"2026-11-24\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"birth\":\"2023-5-1\"}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"weight\":0}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"weight\":200.00000000000000001}",
        "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"weight\":0.00100000000000000001}",
        "{broken"
    })
    @DisplayName("잘못된 필수값·주입 필드·타입·날짜는 400이며 저장하지 않는다")
    void rejectsMalformedOrInvalidInput(String json) throws Exception {
        mvc.perform(post("/api/pets").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.data").doesNotExist());
        verifyNoInteractions(insert);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "has space", "한글", "!invalid"})
    @DisplayName("제공된 재시도 키가 형식에 맞지 않으면 저장하지 않는다")
    void rejectsInvalidKeys(String key) throws Exception {
        mvc.perform(post("/api/pets").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", key).content(minimumJson()))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(insert);
    }

    @Test
    @DisplayName("프로필 미디어 ID는 상세 응답에 담아 저장한다")
    void storesProfileMediaId() throws Exception {
        mvc.perform(post("/api/pets").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\",\"profileMediaId\":\"media\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.profileMedia.mediaId").value("media"));
        verify(insert).createPet(any(), isNull(), eq("member-1"));
    }

    @Test
    @DisplayName("중복 키는 기존 상세를 노출하지 않고 409를 반환한다")
    void duplicateKeyDoesNotRevealExistingPet() throws Exception {
        doThrow(new BusinessException(ErrorCode.IDEMPOTENCY_CONFLICT)).when(insert).createPet(any(), eq("same-key"), eq("member-1"));
        mvc.perform(post("/api/pets").header("X-Account-Id", "test-account").header("X-Internal-Token", "valid").contentType(MediaType.APPLICATION_JSON)
                .header("Idempotency-Key", "same-key").content(minimumJson()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("IDEMPOTENCY_CONFLICT"))
            .andExpect(jsonPath("$.data").doesNotExist())
            .andExpect(header().doesNotExist("Location"));
    }

    @Test
    @DisplayName("토큰이 없으면 등록하지 않는다")
    void rejectsMissingToken() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/api/pets")
                .header("X-User-Id", "forged").contentType(MediaType.APPLICATION_JSON).content(minimumJson()))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        verifyNoInteractions(insert);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{broken", "{\"speciesId\":\"dog\",\"sex\":\"MALE\"}"})
    @DisplayName("토큰이 없으면 잘못된 JSON과 필수값 누락을 모두 인증 실패로 처리한다")
    void rejectsMissingTokenBeforeInvalidBody(String body) throws Exception {
        mvc.perform(post("/api/pets").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        verifyNoInteractions(insert);
    }

    @Test
    @DisplayName("유효하지 않은 토큰은 등록하지 않는다")
    void rejectsInvalidToken() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/api/pets")
                .header("X-Account-Id", "test-account").header("X-Internal-Token", "invalid").contentType(MediaType.APPLICATION_JSON).content(minimumJson()))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        verifyNoInteractions(insert);
    }

    @Test
    @DisplayName("인증 서비스 장애는 등록하지 않고 503을 반환한다")
    void rejectsWhenAuthenticationUnavailable() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/api/pets")
                .header("X-Account-Id", "test-account").header("X-Internal-Token", "unavailable").contentType(MediaType.APPLICATION_JSON).content(minimumJson()))
            .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.code").value("AUTH_SERVICE_UNAVAILABLE"));
        verifyNoInteractions(insert);
    }

    private static String minimumJson() {
        return "{\"name\":\"루이\",\"speciesId\":\"dog\",\"sex\":\"MALE\"}";
    }
}
