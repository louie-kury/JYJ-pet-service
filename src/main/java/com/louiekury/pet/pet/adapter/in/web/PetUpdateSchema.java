package com.louiekury.pet.pet.adapter.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "변경할 필드만 전달합니다. 선택 항목은 null로 지울 수 있습니다.")
public record PetUpdateSchema(String name, String speciesId, String breedId, String profileMediaId,
    LocalDate birth, String sex, Boolean isNeutered, BigDecimal weight, Boolean basicVaccinationCompleted) { }
