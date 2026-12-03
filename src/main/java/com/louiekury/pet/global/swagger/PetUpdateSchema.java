package com.louiekury.pet.global.swagger;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "변경할 필드만 전달합니다. 선택 항목은 null로 지울 수 있습니다.")
@lombok.Getter
@lombok.EqualsAndHashCode
@lombok.ToString
public class PetUpdateSchema {
    private final String name;
    private final String speciesId;
    @Schema(nullable = true)
    private final String breedId;
    @Schema(nullable = true)
    private final String profileMediaId;
    @Schema(nullable = true)
    private final LocalDate birth;
    @Schema(allowableValues = {"MALE", "FEMALE"})
    private final String sex;
    @Schema(nullable = true)
    private final Boolean isNeutered;
    @Schema(nullable = true)
    private final BigDecimal weight;
    @Schema(nullable = true)
    private final Boolean basicVaccinationCompleted;

    public PetUpdateSchema(
        String name,
        String speciesId,
        String breedId,
        String profileMediaId,
        LocalDate birth,
        String sex,
        Boolean isNeutered,
        BigDecimal weight,
        Boolean basicVaccinationCompleted
    ) {
        this.name = name;
        this.speciesId = speciesId;
        this.breedId = breedId;
        this.profileMediaId = profileMediaId;
        this.birth = birth;
        this.sex = sex;
        this.isNeutered = isNeutered;
        this.weight = weight;
        this.basicVaccinationCompleted = basicVaccinationCompleted;
    }

    public String name() {
        return name;
    }

    public String speciesId() {
        return speciesId;
    }

    public String breedId() {
        return breedId;
    }

    public String profileMediaId() {
        return profileMediaId;
    }

    public LocalDate birth() {
        return birth;
    }

    public String sex() {
        return sex;
    }

    public BigDecimal weight() {
        return weight;
    }

    public Boolean basicVaccinationCompleted() {
        return basicVaccinationCompleted;
    }
}
