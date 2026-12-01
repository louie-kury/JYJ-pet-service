package com.louiekury.pet.vaccination.adapter.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "접종 이력 등록 요청")
public record VaccinationRequestSchema(
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String vaccineNameId,
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED) LocalDate vaccinatedOn,
    @Schema(nullable = true) LocalDate nextVaccinationOn, @Schema(nullable = true) Integer doseNumber,
    @Schema(nullable = true) String hospitalName, @Schema(nullable = true) String memo) { }
