package com.louiekury.pet.vaccination.application;

public interface GetVaccinationsUseCase {
    VaccinationPage getVaccinations(String petId, String caregiverId, int page, int size);
}
