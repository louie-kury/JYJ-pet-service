package com.louiekury.pet.vaccine.adapter.in.web;

import com.louiekury.pet.global.swagger.VaccineControllerDocs;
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
public class VaccineController implements VaccineControllerDocs {

    private final VaccineWebAdapter adapter;

    @Override
    @GetMapping
    public ResponseEntity<ApiResponse<List<VaccineResponseDto>>> getVaccines() {
        return adapter.getVaccines();
    }

    @Override
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<VaccineResponseDto>> createVaccine(@Valid @RequestBody CreateVaccineRequestDto request) {
        return adapter.createVaccine(request);
    }
}
