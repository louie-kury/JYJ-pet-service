package com.louiekury.pet.vaccination.application.port.out.dto;

import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder(access = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class VaccinationSummary {

    private final String vaccinationId;
    private final String vaccineNameId;
    private final String vaccineName;
    private final LocalDate vaccinatedOn;
    private final LocalDate nextVaccinationOn;

    public static VaccinationSummary of(
            String vaccinationId,
            String vaccineNameId,
            String vaccineName,
            LocalDate vaccinatedOn,
            LocalDate nextVaccinationOn) {
        return VaccinationSummary.builder()
            .vaccinationId(vaccinationId)
            .vaccineNameId(vaccineNameId)
            .vaccineName(vaccineName)
            .vaccinatedOn(vaccinatedOn)
            .nextVaccinationOn(nextVaccinationOn)
            .build();
    }
}
