package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.vaccination.application.port.in.GetVaccinationsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ListVaccinationsWebAdapter {

    private final GetVaccinationsUseCase useCase;

    public ResponseEntity<ApiResponse<VaccinationListResponseDto>> getVaccinations(
            String petId, String caregiverId, int page, int size) {
        var result = useCase.getVaccinations(petId, caregiverId, page, size);
        return ResponseEntity.ok(ApiResponse.success(VaccinationListResponseDto.from(result)));
    }
}
