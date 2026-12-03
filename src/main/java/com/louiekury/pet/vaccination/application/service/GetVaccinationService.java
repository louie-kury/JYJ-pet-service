package com.louiekury.pet.vaccination.application.service;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.in.GetVaccinationUseCase;
import com.louiekury.pet.vaccination.application.port.out.GetVaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetVaccinationService implements GetVaccinationUseCase {

    private final GetVaccinationPort port;

    @Override
    public Result getVaccination(String petId, String vaccinationId, String caregiverId) {
        if (caregiverId == null || caregiverId.isBlank()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return port.findOwned(petId, vaccinationId, caregiverId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }
}
