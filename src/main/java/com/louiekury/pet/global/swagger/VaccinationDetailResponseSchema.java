package com.louiekury.pet.global.swagger;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "예방접종 상세 조회 응답")
public record VaccinationDetailResponseSchema(Detail data) {
    public record Detail(String vaccinationId, String petId, VaccineName vaccineName, LocalDate vaccinatedOn,
            @Schema(nullable = true) LocalDate nextVaccinationOn,
            @Schema(nullable = true) Integer doseNumber,
            @Schema(nullable = true) String hospitalName,
            @Schema(nullable = true) String memo,
            Instant createdAt, Instant updatedAt) { }
}
