package com.louiekury.pet.global.swagger;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "접종 이력 등록 요청")
@lombok.Getter
@lombok.EqualsAndHashCode
@lombok.ToString
public class VaccinationRequestSchema {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final String vaccineNameId;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final LocalDate vaccinatedOn;
    @Schema(nullable = true)
    private final LocalDate nextVaccinationOn;
    @Schema(nullable = true)
    private final Integer doseNumber;
    @Schema(nullable = true)
    private final String hospitalName;
    @Schema(nullable = true)
    private final String memo;

    public VaccinationRequestSchema(
        String vaccineNameId,
        LocalDate vaccinatedOn,
        LocalDate nextVaccinationOn,
        Integer doseNumber,
        String hospitalName,
        String memo
    ) {
        this.vaccineNameId = vaccineNameId;
        this.vaccinatedOn = vaccinatedOn;
        this.nextVaccinationOn = nextVaccinationOn;
        this.doseNumber = doseNumber;
        this.hospitalName = hospitalName;
        this.memo = memo;
    }

    public String vaccineNameId() {
        return vaccineNameId;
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
}
