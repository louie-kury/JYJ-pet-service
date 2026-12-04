package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccinationSummary;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder(access = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class VaccinationListItemResponseDto {

    private final String vaccinationId;
    private final VaccineNameResponseDto vaccineName;
    private final LocalDate vaccinatedOn;
    private final LocalDate nextVaccinationOn;

    public static VaccinationListItemResponseDto from(VaccinationSummary result) {
        return VaccinationListItemResponseDto.builder()
            .vaccinationId(result.getVaccinationId())
            .vaccineName(VaccineNameResponseDto.of(
                result.getVaccineNameId(),
                result.getVaccineName()
            ))
            .vaccinatedOn(result.getVaccinatedOn())
            .nextVaccinationOn(result.getNextVaccinationOn())
            .build();
    }
}
