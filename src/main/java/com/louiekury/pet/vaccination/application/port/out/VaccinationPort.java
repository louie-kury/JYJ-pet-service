package com.louiekury.pet.vaccination.application.port.out;

import com.louiekury.pet.vaccination.application.service.CreateVaccinationService;
import java.util.Optional;

public interface VaccinationPort {
    record SavedRequest(CreateVaccinationService.Result result, String vaccineNameId) { }
    boolean isOwnedPet(String petId, String caregiverId);
    Optional<CreateVaccinationService.VaccineName> findVaccineName(String id);
    Optional<SavedRequest> findRequest(String petId, String caregiverId, String key);
    boolean saveIfOwned(CreateVaccinationService.Result vaccination, String caregiverId, String key, String requestVaccineNameId);
}
