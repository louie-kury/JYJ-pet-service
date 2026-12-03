package com.louiekury.pet.vaccination.application.service;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.in.UpdateVaccinationUseCase;
import com.louiekury.pet.vaccination.application.port.out.UpdateVaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.VaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateVaccinationService implements UpdateVaccinationUseCase {

    private final UpdateVaccinationPort port;
    private final VaccinationPort vaccinationPort;

    @Override
    public Result update(String petId, String vaccinationId, String caregiverId, Map<String, Object> changes) {

        if (caregiverId == null || caregiverId.isBlank()) throw new BusinessException(ErrorCode.UNAUTHORIZED);

        if (changes.isEmpty()) throw new BusinessException(ErrorCode.EMPTY_UPDATE);

        if ((changes.containsKey("vaccineNameId") && (!(changes.get("vaccineNameId") instanceof String id) || id.isBlank()))
            || (changes.containsKey("vaccinatedOn") && changes.get("vaccinatedOn") == null)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        if (!port.exists(petId, vaccinationId, caregiverId)) throw new BusinessException(ErrorCode.NOT_FOUND);

        Map<String, Object> values = new LinkedHashMap<>(changes);

        if (changes.containsKey("vaccineNameId")) {
            var vaccine = vaccinationPort.findVaccineName((String) changes.get("vaccineNameId"))
                .orElseThrow(() -> new BusinessException(ErrorCode.VACCINE_NAME_NOT_FOUND));
            values.put("vaccineNameId", vaccine.vaccineNameId());
            values.put("vaccineName", vaccine.name());
        }

        return port.update(petId, vaccinationId, caregiverId, values)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }
}
