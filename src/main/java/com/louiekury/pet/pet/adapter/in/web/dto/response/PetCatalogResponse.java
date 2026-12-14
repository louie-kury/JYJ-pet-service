package com.louiekury.pet.pet.adapter.in.web.dto.response;

import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PetCatalogResponse {

    private final List<SpeciesItem> species;
    private final List<BreedItem> breeds;

    @Getter
    @RequiredArgsConstructor
    public static class SpeciesItem {
        private final String id;
        private final String name;
    }

    @Getter
    @RequiredArgsConstructor
    public static class BreedItem {
        private final String id;
        private final String speciesId;
        private final String name;
    }
}
