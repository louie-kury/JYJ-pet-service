package com.louiekury.pet.vaccination.application;

import java.util.Optional;

public interface VaccinationPort {
    boolean isOwnedPet(String petId, String caregiverId);
    Optional<CreateVaccinationService.VaccineName> findVaccineName(String id);
    Optional<CreateVaccinationService.Result> findRequest(String petId, String caregiverId, String key);
    boolean saveIfOwned(CreateVaccinationService.Result vaccination, String caregiverId, String key);
}
