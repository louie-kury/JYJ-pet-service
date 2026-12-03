package com.louiekury.pet.vaccination.application.service;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.in.DeleteVaccinationUseCase;
import com.louiekury.pet.vaccination.application.port.out.DeleteVaccinationPort;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteVaccinationService implements DeleteVaccinationUseCase {

    private final DeleteVaccinationPort port;
    private final Clock clock;

    @Override
    public void delete(String petId, String vaccinationId, String caregiverId) {

        if (caregiverId == null || caregiverId.isBlank()) throw new BusinessException(ErrorCode.UNAUTHORIZED);

        if (!port.delete(petId, vaccinationId, caregiverId, clock.instant())) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
    }
}
