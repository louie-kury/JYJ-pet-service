package com.louiekury.pet.vaccination.application.port.out;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccinationPage;
import java.util.Optional;

public interface ListVaccinationsPort {
    Optional<VaccinationPage> findOwned(String petId, String caregiverId, int page, int size);
}
