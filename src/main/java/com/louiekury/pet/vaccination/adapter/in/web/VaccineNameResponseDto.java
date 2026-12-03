package com.louiekury.pet.vaccination.adapter.in.web;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder(access = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class VaccineNameResponseDto {

    private final String vaccineNameId;
    private final String name;

    public static VaccineNameResponseDto of(
            String vaccineNameId,
            String name) {
        return VaccineNameResponseDto.builder()
            .vaccineNameId(vaccineNameId)
            .name(name)
            .build();
    }
}
