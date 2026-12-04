package com.louiekury.pet.vaccination.application.port.in;

import com.louiekury.pet.vaccination.application.port.out.dto.Result;

public interface GetVaccinationUseCase {
    Result getVaccination(String petId, String vaccinationId, String caregiverId);
}
