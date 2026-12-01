package com.louiekury.pet.vaccine.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.vaccine.adapter.in.web.dto.request.CreateVaccineRequestDto;
import com.louiekury.pet.vaccine.adapter.in.web.dto.response.VaccineResponseDto;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vaccine-names")
@RequiredArgsConstructor
public class VaccineController {
    private final VaccineWebAdapter adapter;

    @Operation(summary = "접종명 목록 조회")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "접종명 조회 장애", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "성공")
    @GetMapping
    public ResponseEntity<ApiResponse<List<VaccineResponseDto>>> getVaccines() {
        return adapter.getVaccines();
    }

    @Operation(summary = "접종명 등록")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "입력 오류", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "접종명 중복", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "접종명 저장 장애", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "성공")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<VaccineResponseDto>> createVaccine(@Valid @RequestBody CreateVaccineRequestDto request) {
        return adapter.createVaccine(request);
    }
}
