package com.louiekury.pet.vaccination.application.port.out.dto;

import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder(access = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class VaccinationPage {

    private final List<VaccinationSummary> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final boolean hasNext;

    public static VaccinationPage of(
            List<VaccinationSummary> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext) {
        return VaccinationPage.builder()
            .content(List.copyOf(content))
            .page(page)
            .size(size)
            .totalElements(totalElements)
            .totalPages(totalPages)
            .hasNext(hasNext)
            .build();
    }
}
