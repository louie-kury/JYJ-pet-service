package com.louiekury.pet.global.swagger;

import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.JsonNode;

public interface UpdateVaccinationControllerDocs {

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "예방접종 이력 수정", description = "변경할 필드만 전달합니다. 선택 필드는 null로 지울 수 있습니다.")
    @ApiResponse(responseCode = "200", description = "수정 성공",
        content = @Content(schema = @Schema(implementation = VaccinationDetailResponseSchema.class)))

    @ApiResponse(
        responseCode = "400",
        description = "입력 오류",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(responseCode = "401",
        description = "인증 필요",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "404",
        description = "반려동물, 이력 또는 접종명 없음",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )

    @ApiResponse(
        responseCode = "503",
        description = "저장소 장애",
        content = @Content(schema = @Schema(implementation = ApiErrorSchema.class))
    )
    ResponseEntity<com.louiekury.pet.global.web.response.ApiResponse<Result>> update(
        String petId,
        String vaccinationId,
        @Parameter(hidden = true) String caregiverId,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(schema = @Schema(implementation = UpdateVaccinationRequestSchema.class))
        ) JsonNode body);
}
