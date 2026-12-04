package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccinationPage;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder(access = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class VaccinationListResponseDto {

    private final List<VaccinationListItemResponseDto> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final boolean hasNext;

    public static VaccinationListResponseDto from(VaccinationPage result) {
        return VaccinationListResponseDto.builder()
            .content(result.getContent().stream().map(VaccinationListItemResponseDto::from).toList())
            .page(result.getPage())
            .size(result.getSize())
            .totalElements(result.getTotalElements())
            .totalPages(result.getTotalPages())
            .hasNext(result.isHasNext())
            .build();
    }
}
