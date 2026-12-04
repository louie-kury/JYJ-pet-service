package com.louiekury.pet.vaccination.application.port.out;

import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import java.util.Map;
import java.util.Optional;

public interface UpdateVaccinationPort {

    boolean exists(String petId, String vaccinationId, String caregiverId);

    Optional<Result> update(String petId, String vaccinationId, String caregiverId, Map<String, Object> changes);
}
