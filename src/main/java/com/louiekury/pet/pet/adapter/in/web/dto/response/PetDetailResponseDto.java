package com.louiekury.pet.pet.adapter.in.web.dto.response;

import com.louiekury.pet.global.web.response.ApiTime;
import com.louiekury.pet.pet.application.port.in.dto.PetResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import com.louiekury.pet.pet.adapter.in.web.mapper.PetPhotoWebMapper;
import com.louiekury.pet.pet.adapter.in.web.vo.MediaRefResponseVo;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PetDetailResponseDto {

    private final String petId;
    private final String name;
    private final PetResult.Species species;
    private final PetResult.Breed breed;
    private final MediaRefResponseVo profileMedia;
    private final LocalDate birth;
    private final PetResult.Age age;
    private final String sex;
    private final Boolean isNeutered;
    private final BigDecimal weight;
    private final Boolean basicVaccinationCompleted;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static PetDetailResponseDto from(PetResult result) {
        return PetDetailResponseDto.builder()
            .petId(result.getPetId())
            .name(result.getName())
            .species(result.getSpecies())
            .breed(result.getBreed())
            .profileMedia(PetPhotoWebMapper.toVo(result.getProfileMedia()))
            .birth(result.getBirth())
            .age(result.getAge())
            .sex(result.getSex())
            .isNeutered(result.getIsNeutered())
            .weight(result.getWeight())
            .basicVaccinationCompleted(result.getBasicVaccinationCompleted())
            .createdAt(ApiTime.from(result.getCreatedAt()))
            .updatedAt(ApiTime.from(result.getUpdatedAt()))
            .build();
    }
}
