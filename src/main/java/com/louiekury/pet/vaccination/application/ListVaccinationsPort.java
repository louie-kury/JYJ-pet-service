package com.louiekury.pet.vaccination.application;

import java.util.List;
import java.util.Optional;

public interface ListVaccinationsPort {
    Optional<List<VaccinationSummary>> findOwned(String petId, String caregiverId);
}
