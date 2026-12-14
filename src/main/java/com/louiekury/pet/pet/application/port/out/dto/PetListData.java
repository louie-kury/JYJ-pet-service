package com.louiekury.pet.pet.application.port.out.dto;

import com.louiekury.pet.pet.application.port.in.dto.MediaRef;
import com.louiekury.pet.pet.domain.model.PetSpecies;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PetListData {

    private final String petId;
    private final String name;
    private final PetSpecies species;
    private final String breedId;
    private final String breedName;
    private final String profileMediaId;
    private final MediaRef profileMedia;
    private final LocalDate birth;
    private final String sex;

    public static PetListData of(String petId, String name, PetSpecies species, String breedId,
            String breedName, String profileMediaId, LocalDate birth, String sex) {
        return of(petId, name, species, breedId, breedName, profileMediaId, birth, sex, null);
    }

    public static PetListData of(String petId, String name, PetSpecies species, String breedId,
            String breedName, String profileMediaId, LocalDate birth, String sex, MediaRef profileMedia) {
        return PetListData.builder()
            .petId(petId)
            .name(name)
            .species(species)
            .breedId(breedId)
            .breedName(breedName)
            .profileMediaId(profileMediaId)
            .profileMedia(profileMedia)
            .birth(birth)
            .sex(sex)
            .build();
    }
}
