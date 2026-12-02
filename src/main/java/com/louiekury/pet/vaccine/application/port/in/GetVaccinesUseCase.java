package com.louiekury.pet.vaccine.application.port.in;

import com.louiekury.pet.vaccine.application.port.in.dto.VaccineResult;
import java.util.List;

public interface GetVaccinesUseCase {
    List<VaccineResult> getVaccines();
}
