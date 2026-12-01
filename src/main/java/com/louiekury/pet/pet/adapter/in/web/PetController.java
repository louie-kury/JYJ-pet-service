package com.louiekury.pet.pet.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.louiekury.pet.global.web.response.ApiResponse;
import org.springframework.web.bind.annotation.PathVariable;
import com.louiekury.pet.pet.adapter.in.web.dto.request.CreatePetRequestDto;
import com.louiekury.pet.pet.adapter.in.web.dto.response.PetDetailResponseDto;
import com.louiekury.pet.pet.adapter.in.web.dto.response.PetListResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@RequestMapping("/api/pets")
public class PetController {

    private final PetWebAdapter petWebAdapter;

    @Operation(summary = "반려동물 상세 조회")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "반려동물을 찾을 수 없음", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "인증 서비스 장애", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "성공")
    @GetMapping("/{petId}")
    public ResponseEntity<ApiResponse<PetDetailResponseDto>> getPet(
            @PathVariable String petId,
            @Parameter(hidden = true) @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return petWebAdapter.getPet(petId, caregiverId);
    }

    @Operation(summary = "내 반려동물 목록 조회")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "페이지 입력 오류", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "인증 또는 목록 조회 장애", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "성공")
    @GetMapping
    public ResponseEntity<ApiResponse<PetListResponseDto>> getPets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size,
            @Parameter(hidden = true) @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return petWebAdapter.getPets(page, size, caregiverId);
    }

    @Operation(summary = "반려동물 등록")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "입력 오류", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "멱등성 키 충돌", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "인증 또는 저장 장애", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "성공")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<PetDetailResponseDto>> createPet(
            @Valid @RequestBody CreatePetRequestDto request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Parameter(hidden = true) @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return petWebAdapter.createPet(request, idempotencyKey, caregiverId);
    }
}
