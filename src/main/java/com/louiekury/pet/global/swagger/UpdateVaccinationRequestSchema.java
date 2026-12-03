package com.louiekury.pet.global.swagger;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "수정할 항목만 전달합니다. 선택 항목은 null로 지울 수 있습니다.")
public record UpdateVaccinationRequestSchema(
    String vaccineNameId, LocalDate vaccinatedOn, @Schema(nullable = true) LocalDate nextVaccinationOn,
    @Schema(nullable = true) Integer doseNumber, @Schema(nullable = true) String hospitalName,
    @Schema(nullable = true) String memo) { }
