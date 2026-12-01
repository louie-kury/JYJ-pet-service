package com.louiekury.pet.vaccination.application;

import java.util.Optional;

public interface ListVaccinationsPort {
    Optional<VaccinationPage> findOwned(String petId, String caregiverId, int page, int size);
}
