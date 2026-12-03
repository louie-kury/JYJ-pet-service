package com.louiekury.pet.vaccine.application.service;

import com.louiekury.pet.vaccine.application.port.in.dto.VaccineResult;
import com.louiekury.pet.vaccine.domain.model.Vaccine;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccine.application.port.in.CreateVaccineUseCase;
import com.louiekury.pet.vaccine.application.port.out.CreateVaccinePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateVaccineService implements CreateVaccineUseCase {

    private final CreateVaccinePort port;

    @Override
    public VaccineResult createVaccine(String name) {

        String normalized = name == null ? null : name.strip();

        if (normalized == null || normalized.isBlank()
                || normalized.codePointCount(0, normalized.length()) > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        Vaccine vaccine = Vaccine.create(normalized);
        VaccineResult result = new VaccineResult(vaccine.vaccineNameId(), vaccine.name());
        port.createVaccine(result);

        return result;
    }
}
