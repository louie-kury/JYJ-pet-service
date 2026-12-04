package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.global.swagger.GetVaccinationControllerDocs;
import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class GetVaccinationController implements GetVaccinationControllerDocs {

    private final GetVaccinationWebAdapter adapter;

    @Override
    @GetMapping("/api/pets/{petId}/vaccinations/{vaccinationId}")
    public ResponseEntity<ApiResponse<Result>> getVaccination(
        @PathVariable String petId,
        @PathVariable String vaccinationId,
        @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return adapter.getVaccination(petId, vaccinationId, caregiverId);
    }
}
