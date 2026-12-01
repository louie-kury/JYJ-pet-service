package com.louiekury.pet.vaccination.application;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListVaccinationsService {
    private final ListVaccinationsPort port;

    public record Summary(String vaccinationId, CreateVaccinationService.VaccineName vaccineName,
                          LocalDate vaccinatedOn, LocalDate nextVaccinationOn) { }
    public record Page(List<Summary> content, int page, int size, long totalElements, int totalPages, boolean hasNext) { }

    public Page list(String petId, String caregiverId, int page, int size) {
        if (caregiverId == null || caregiverId.isBlank()) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        if (page < 0 || size < 1 || size > 100) throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        List<Summary> records = port.findOwned(petId, caregiverId).orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND))
            .stream().sorted(Comparator.comparing(Summary::vaccinatedOn).reversed().thenComparing(Summary::vaccinationId)).toList();
        int total = records.size();
        int from = (int) Math.min((long) page * size, total);
        int to = (int) Math.min((long) from + size, total);
        int pages = (int) (((long) total + size - 1) / size);
        return new Page(records.subList(from, to), page, size, total, pages, to < total);
    }

    public interface ListVaccinationsPort {
        Optional<List<Summary>> findOwned(String petId, String caregiverId);
    }
}
