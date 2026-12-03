package com.louiekury.pet.global.swagger;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "예방접종 상세 조회 응답")
@lombok.Getter
@lombok.EqualsAndHashCode
@lombok.ToString
public class VaccinationDetailResponseSchema {
    private final Detail data;

    public VaccinationDetailResponseSchema(Detail data) {
        this.data = data;
    }

    public Detail data() {
        return data;
    }

    @lombok.Getter
    @lombok.EqualsAndHashCode
    @lombok.ToString
    public static class Detail {
        private final String vaccinationId;
        private final String petId;
        private final VaccineName vaccineName;
        private final LocalDate vaccinatedOn;
        @Schema(nullable = true)
        private final LocalDate nextVaccinationOn;
        @Schema(nullable = true)
        private final Integer doseNumber;
        @Schema(nullable = true)
        private final String hospitalName;
        @Schema(nullable = true)
        private final String memo;
        private final Instant createdAt;
        private final Instant updatedAt;

        public Detail(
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
}
