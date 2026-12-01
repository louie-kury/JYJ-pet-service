package com.louiekury.pet.vaccine.adapter.in.web;

import com.louiekury.pet.global.config.ApiErrorSchema;
import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.vaccine.adapter.in.web.dto.request.CreateVaccineRequestDto;
import com.louiekury.pet.vaccine.adapter.in.web.dto.response.VaccineResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.springframework.http.ResponseEntity;

public interface VaccineControllerDocs {

    @Operation(summary = "접종명 목록 조회")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "접종명 조회 장애", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "성공")
    ResponseEntity<ApiResponse<List<VaccineResponseDto>>> getVaccines();

    @Operation(summary = "접종명 등록")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "입력 오류", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "접종명 중복", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "접종명 저장 장애", content = @Content(schema = @Schema(implementation = ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "성공")
    ResponseEntity<ApiResponse<VaccineResponseDto>> createVaccine(CreateVaccineRequestDto request);
}
