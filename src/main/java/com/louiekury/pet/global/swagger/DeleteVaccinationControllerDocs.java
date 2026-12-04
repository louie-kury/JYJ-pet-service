package com.louiekury.pet.global.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;

public interface DeleteVaccinationControllerDocs {

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "예방접종 이력 삭제")
    @ApiResponse(responseCode = "204", description = "삭제 성공", content = @Content)
    @ApiResponse(responseCode = "401", description = "인증 필요",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @ApiResponse(responseCode = "404", description = "반려동물 또는 이력을 찾을 수 없음",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @ApiResponse(responseCode = "503", description = "인증 또는 저장 장애",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    ResponseEntity<Void> delete(String petId, String vaccinationId, @Parameter(hidden = true) String caregiverId);
}
