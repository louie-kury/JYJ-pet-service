package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.vaccination.application.VaccinationPage;
import com.louiekury.pet.vaccination.application.VaccinationSummary;
import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder(access = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class VaccinationListResponseDto {
    private final List<Item> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final boolean hasNext;

    public static VaccinationListResponseDto from(VaccinationPage result) {
        return VaccinationListResponseDto.builder().content(result.getContent().stream().map(Item::from).toList())
            .page(result.getPage()).size(result.getSize()).totalElements(result.getTotalElements())
            .totalPages(result.getTotalPages()).hasNext(result.isHasNext()).build();
    }

    @Getter
    @Builder(access = AccessLevel.PRIVATE)
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Item {
        private final String vaccinationId;
        private final VaccineName vaccineName;
        private final LocalDate vaccinatedOn;
        private final LocalDate nextVaccinationOn;

        public static Item from(VaccinationSummary result) {
            return Item.builder().vaccinationId(result.getVaccinationId())
                .vaccineName(VaccineName.of(result.getVaccineNameId(), result.getVaccineName()))
                .vaccinatedOn(result.getVaccinatedOn()).nextVaccinationOn(result.getNextVaccinationOn()).build();
        }
    }

    @Getter
    @Builder(access = AccessLevel.PRIVATE)
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static class VaccineName {
        private final String vaccineNameId;
        private final String name;

        public static VaccineName of(String vaccineNameId, String name) {
            return VaccineName.builder().vaccineNameId(vaccineNameId).name(name).build();
        }
    }
}
