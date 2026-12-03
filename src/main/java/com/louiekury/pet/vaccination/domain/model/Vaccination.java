package com.louiekury.pet.vaccination.domain.model;

import java.time.LocalDate;
import java.util.UUID;

@lombok.Getter
@lombok.EqualsAndHashCode
@lombok.ToString
public class Vaccination {
    private final String vaccinationId;
    private final String petId;
    private final String vaccineNameId;
    private final String vaccineName;
    private final LocalDate vaccinatedOn;
    private final LocalDate nextVaccinationOn;
    private final Integer doseNumber;
    private final String hospitalName;
    private final String memo;

    public Vaccination(
        String vaccinationId,
        String petId,
        String vaccineNameId,
        String vaccineName,
        LocalDate vaccinatedOn,
        LocalDate nextVaccinationOn,
        Integer doseNumber,
        String hospitalName,
        String memo
    ) {
        this.vaccinationId = vaccinationId;
        this.petId = petId;
        this.vaccineNameId = vaccineNameId;
        this.vaccineName = vaccineName;
        this.vaccinatedOn = vaccinatedOn;
        this.nextVaccinationOn = nextVaccinationOn;
        this.doseNumber = doseNumber;
        this.hospitalName = hospitalName;
        this.memo = memo;
    }

    public String vaccinationId() {
        return vaccinationId;
    }

    public String petId() {
        return petId;
    }

    public String vaccineNameId() {
        return vaccineNameId;
    }

    public String vaccineName() {
        return vaccineName;
    }

    public LocalDate vaccinatedOn() {
        return vaccinatedOn;
    }

    public LocalDate nextVaccinationOn() {
        return nextVaccinationOn;
    }

    public Integer doseNumber() {
        return doseNumber;
    }

    public String hospitalName() {
        return hospitalName;
    }

    public String memo() {
        return memo;
    }
    public static Vaccination create(String petId, String vaccineNameId, String vaccineName,
            LocalDate vaccinatedOn, LocalDate nextVaccinationOn, Integer doseNumber, String hospitalName, String memo) {
        return new Vaccination(UUID.randomUUID().toString(), petId, vaccineNameId, vaccineName,
            vaccinatedOn, nextVaccinationOn, doseNumber, hospitalName, memo);
    }
}
