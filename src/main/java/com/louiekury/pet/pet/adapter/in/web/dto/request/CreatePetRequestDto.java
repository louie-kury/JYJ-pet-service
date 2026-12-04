package com.louiekury.pet.pet.adapter.in.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreatePetRequestDto {

    @NotBlank(message = "반려동물 이름은 필수입니다.")
    private String name;

    @NotBlank(message = "반려동물 종은 필수입니다.")
    private String speciesId;

    @Schema(nullable = true)
    private String breedId;

    @Schema(nullable = true)
    private String profileMediaId;

    @Schema(nullable = true)
    private LocalDate birth;

    @NotBlank(message = "반려동물 성별은 필수입니다.")
    @Schema(allowableValues = {"MALE", "FEMALE"})
    private String sex;

    @Schema(nullable = true)
    private Boolean isNeutered;

    @Schema(nullable = true)
    private BigDecimal weight;

    @Schema(nullable = true)
    private Boolean basicVaccinationCompleted;

}
