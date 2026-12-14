package com.louiekury.pet.pet.adapter.in.web;

import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.pet.adapter.in.web.dto.response.PetCatalogResponse;
import com.louiekury.pet.pet.adapter.out.persistence.PetCatalogQuery;
import com.louiekury.pet.pet.adapter.out.persistence.PetCatalogQuery.Catalog;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pet-catalog")
@RequiredArgsConstructor
public class PetCatalogController {

    private final PetCatalogQuery catalog;

    @GetMapping
    public ResponseEntity<ApiResponse<PetCatalogResponse>> getCatalog() {
        Catalog loaded = catalog.load();
        return ResponseEntity.ok(ApiResponse.success(new PetCatalogResponse(
            loaded.species().stream().map(item -> new PetCatalogResponse.SpeciesItem(item.id(), item.name())).toList(),
            loaded.breeds().stream()
                .map(item -> new PetCatalogResponse.BreedItem(item.id(), item.speciesId(), item.name()))
                .toList())));
    }
}
