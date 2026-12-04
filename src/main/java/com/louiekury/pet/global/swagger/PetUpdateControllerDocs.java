package com.louiekury.pet.global.swagger;

import com.louiekury.pet.pet.adapter.in.web.dto.request.UpdatePetRequest;
import com.louiekury.pet.pet.adapter.in.web.dto.response.PetDetailResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;

public interface PetUpdateControllerDocs {

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "반려동물 수정")
    @ApiResponse(
        responseCode = "400",
        description = "입력 오류 또는 수정 항목 없음",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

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
        description = "인증 또는 저장 장애",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(responseCode = "200", description = "성공")
    ResponseEntity<com.louiekury.pet.global.web.response.ApiResponse<PetDetailResponseDto>> updatePet(
            String petId,
            @RequestBody(
                required = true,
                content = @Content(schema = @Schema(implementation = PetUpdateSchema.class))
            ) UpdatePetRequest request,
            @Parameter(hidden = true) String caregiverId);
}
