package com.louiekury.pet.vaccination.application.port.out;

import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import java.util.Optional;

public interface GetVaccinationPort {
    Optional<Result> findOwned(String petId, String vaccinationId, String caregiverId);
}
