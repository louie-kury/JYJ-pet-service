package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.vaccination.application.port.in.DeleteVaccinationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeleteVaccinationWebAdapter {

    private final DeleteVaccinationUseCase useCase;

    public ResponseEntity<Void> delete(String petId, String vaccinationId, String caregiverId) {
        useCase.delete(petId, vaccinationId, caregiverId);
        return ResponseEntity.noContent().build();
    }
}
