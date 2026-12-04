package com.louiekury.pet.vaccination.application.port.out.dto;

import java.time.Instant;
import java.time.LocalDate;

@lombok.Getter
@lombok.EqualsAndHashCode
@lombok.ToString
public class Result {
    private final String vaccinationId;
    private final String petId;
    private final VaccineName vaccineName;
    private final LocalDate vaccinatedOn;
    private final LocalDate nextVaccinationOn;
    private final Integer doseNumber;
    private final String hospitalName;
    private final String memo;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Result(
        String vaccinationId,
        String petId,
        VaccineName vaccineName,
        LocalDate vaccinatedOn,
        LocalDate nextVaccinationOn,
        Integer doseNumber,
        String hospitalName,
        String memo,
        Instant createdAt,
        Instant updatedAt
    ) {
        this.vaccinationId = vaccinationId;
        this.petId = petId;
        this.vaccineName = vaccineName;
        this.vaccinatedOn = vaccinatedOn;
        this.nextVaccinationOn = nextVaccinationOn;
        this.doseNumber = doseNumber;
        this.hospitalName = hospitalName;
        this.memo = memo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String vaccinationId() {
        return vaccinationId;
    }

    public String petId() {
        return petId;
    }

    public VaccineName vaccineName() {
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

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
