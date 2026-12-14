package com.louiekury.pet.global.swagger;

import com.louiekury.pet.pet.adapter.in.web.dto.request.CreatePetRequestDto;
import com.louiekury.pet.pet.adapter.in.web.dto.response.PetDetailResponseDto;
import com.louiekury.pet.pet.adapter.in.web.dto.response.PetListResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;

public interface PetControllerDocs {

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "반려동물 상세 조회")
    @ApiResponse(
        responseCode = "401",
        description = "인증 필요",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "404",
        description = "반려동물을 찾을 수 없음",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "503",
        description = "인증 또는 반려동물 조회 장애",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(responseCode = "200", description = "성공")
    ResponseEntity<com.louiekury.pet.global.web.response.ApiResponse<PetDetailResponseDto>> getPet(
            String petId,
            @Parameter(hidden = true) String caregiverId);

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "내 반려동물 목록 조회")
    @ApiResponse(
        responseCode = "400",
        description = "페이지 입력 오류",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "401",
        description = "인증 필요",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "503",
        description = "인증 또는 목록 조회 장애",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )
    @ApiResponse(responseCode = "200", description = "성공")
    ResponseEntity<com.louiekury.pet.global.web.response.ApiResponse<PetListResponseDto>> getPets(
            int page,
            int size,
            @Parameter(hidden = true) String caregiverId);

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "반려동물 등록")
    @ApiResponse(
        responseCode = "400",
        description = "입력 오류",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "401",
        description = "인증 필요",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "409",
        description = "멱등성 키 충돌",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "503",
        description = "인증 또는 저장 장애",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(responseCode = "201", description = "성공")
    ResponseEntity<com.louiekury.pet.global.web.response.ApiResponse<PetDetailResponseDto>> createPet(
            CreatePetRequestDto request,
            @Parameter(description = "사진을 포함한 등록에서는 필수입니다. 같은 요청을 재시도할 때 같은 키를 사용합니다.")
            String idempotencyKey,
            @Parameter(hidden = true) String caregiverId);
}
