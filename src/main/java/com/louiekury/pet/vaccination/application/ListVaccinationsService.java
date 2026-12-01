package com.louiekury.pet.vaccination.application;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListVaccinationsService implements GetVaccinationsUseCase {
    private final ListVaccinationsPort port;

    @Override
    public VaccinationPage getVaccinations(String petId, String caregiverId, int page, int size) {
        if (caregiverId == null || caregiverId.isBlank()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        return port.findOwned(petId, caregiverId, page, size)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }
}
