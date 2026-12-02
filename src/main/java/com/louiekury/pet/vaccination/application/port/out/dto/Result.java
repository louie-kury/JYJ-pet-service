package com.louiekury.pet.vaccination.application.port.out.dto;

import java.time.Instant;
import java.time.LocalDate;

public record Result(String vaccinationId, String petId, VaccineName vaccineName, LocalDate vaccinatedOn,
        LocalDate nextVaccinationOn, Integer doseNumber, String hospitalName, String memo,
        Instant createdAt, Instant updatedAt) { }
