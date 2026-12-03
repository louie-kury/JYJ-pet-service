package com.louiekury.pet.vaccination.application.port.in;

import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import java.util.Map;

public interface UpdateVaccinationUseCase {
    Result update(String petId, String vaccinationId, String caregiverId, Map<String, Object> changes);
}
