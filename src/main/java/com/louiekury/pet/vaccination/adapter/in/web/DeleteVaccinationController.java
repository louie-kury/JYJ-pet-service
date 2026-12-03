package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.global.swagger.DeleteVaccinationControllerDocs;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DeleteVaccinationController implements DeleteVaccinationControllerDocs {

    private final DeleteVaccinationWebAdapter adapter;

    @Override
    @DeleteMapping("/api/pets/{petId}/vaccinations/{vaccinationId}")
    public ResponseEntity<Void> delete(
        @PathVariable String petId,
        @PathVariable String vaccinationId,
        @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return adapter.delete(petId, vaccinationId, caregiverId);
    }
}
