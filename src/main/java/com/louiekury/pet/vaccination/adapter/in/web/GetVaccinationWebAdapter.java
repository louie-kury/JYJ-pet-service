package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.vaccination.application.port.in.GetVaccinationUseCase;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetVaccinationWebAdapter {

    private final GetVaccinationUseCase useCase;

    public ResponseEntity<ApiResponse<Result>> getVaccination(String petId, String vaccinationId, String caregiverId) {
        return ResponseEntity.ok(ApiResponse.success(useCase.getVaccination(petId, vaccinationId, caregiverId)));
    }
}
