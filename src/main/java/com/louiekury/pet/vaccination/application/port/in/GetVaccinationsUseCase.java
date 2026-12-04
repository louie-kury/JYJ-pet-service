package com.louiekury.pet.vaccination.application.port.in;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccinationPage;
public interface GetVaccinationsUseCase {
    VaccinationPage getVaccinations(String petId, String caregiverId, int page, int size);
}
