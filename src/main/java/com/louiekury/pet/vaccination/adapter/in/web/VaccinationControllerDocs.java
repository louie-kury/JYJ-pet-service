package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.global.config.ApiErrorSchema;
import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.vaccination.application.CreateVaccinationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.JsonNode;

public interface VaccinationControllerDocs {

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "예방접종 이력 등록")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "입력 오류", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "반려동물 또는 접종명을 찾을 수 없음", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "멱등성 키 충돌", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "인증 또는 저장 장애", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "성공")
    ResponseEntity<ApiResponse<CreateVaccinationService.Result>> create(String petId,
            @Parameter(hidden = true) String caregiverId,
            String key,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = VaccinationRequestSchema.class)))
            JsonNode body);
}
