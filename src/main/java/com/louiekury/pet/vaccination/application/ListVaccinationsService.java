package com.louiekury.pet.vaccination.application;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import java.util.Comparator;
import java.util.List;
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

        List<VaccinationSummary> entries = port.findOwned(petId, caregiverId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND))
            .stream()
            .sorted(Comparator.comparing(VaccinationSummary::getVaccinatedOn).reversed()
                .thenComparing(VaccinationSummary::getVaccinationId))
            .toList();

        int total = entries.size();
        int from = (int) Math.min((long) page * size, total);
        int to = (int) Math.min((long) from + size, total);
        int pages = (int) (((long) total + size - 1) / size);

        return VaccinationPage.of(
            entries.subList(from, to),
            page,
            size,
            total,
            pages,
            to < total
        );
    }
}
