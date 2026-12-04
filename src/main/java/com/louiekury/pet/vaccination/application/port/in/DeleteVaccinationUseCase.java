package com.louiekury.pet.vaccination.application.port.in;

public interface DeleteVaccinationUseCase {
    void delete(String petId, String vaccinationId, String caregiverId);
}
