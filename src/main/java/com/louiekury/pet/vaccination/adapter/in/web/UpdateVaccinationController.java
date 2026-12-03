package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.global.swagger.UpdateVaccinationControllerDocs;
import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequiredArgsConstructor
public class UpdateVaccinationController implements UpdateVaccinationControllerDocs {

    private final UpdateVaccinationWebAdapter adapter;

    @Override
    @PatchMapping(value = "/api/pets/{petId}/vaccinations/{vaccinationId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Result>> update(
        @PathVariable String petId,
        @PathVariable String vaccinationId,
        @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId,
        @RequestBody JsonNode body) {
        return ResponseEntity.ok(ApiResponse.success(adapter.update(petId, vaccinationId, caregiverId, body)));
    }
}
