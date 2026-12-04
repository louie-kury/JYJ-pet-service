package com.louiekury.pet.global.swagger;

import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;

public interface GetVaccinationControllerDocs {

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "예방접종 이력 상세 조회")
    @ApiResponse(responseCode = "200", description = "성공",
        content = @Content(schema = @Schema(implementation = VaccinationDetailResponseSchema.class)))
    @ApiResponse(responseCode = "401", description = "인증 필요",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @ApiResponse(responseCode = "404", description = "반려동물 또는 이력을 찾을 수 없음",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @ApiResponse(responseCode = "503", description = "인증 또는 조회 장애",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    ResponseEntity<com.louiekury.pet.global.web.response.ApiResponse<Result>> getVaccination(
        String petId, String vaccinationId, @Parameter(hidden = true) String caregiverId);
}
