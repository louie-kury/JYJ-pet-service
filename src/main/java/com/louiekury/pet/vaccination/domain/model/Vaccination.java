package com.louiekury.pet.vaccination.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record Vaccination(String vaccinationId, String petId, String vaccineNameId, String vaccineName,
        LocalDate vaccinatedOn, LocalDate nextVaccinationOn, Integer doseNumber, String hospitalName, String memo) {

    public static Vaccination create(String petId, String vaccineNameId, String vaccineName,
            LocalDate vaccinatedOn, LocalDate nextVaccinationOn, Integer doseNumber, String hospitalName, String memo) {
        return new Vaccination(UUID.randomUUID().toString(), petId, vaccineNameId, vaccineName,
            vaccinatedOn, nextVaccinationOn, doseNumber, hospitalName, memo);
    }
}
