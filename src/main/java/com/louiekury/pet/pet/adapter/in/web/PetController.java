package com.louiekury.pet.pet.adapter.in.web;

import com.louiekury.pet.global.swagger.PetControllerDocs;
import com.louiekury.pet.global.web.response.ApiResponse;
import org.springframework.web.bind.annotation.PathVariable;
import com.louiekury.pet.pet.adapter.in.web.dto.request.CreatePetRequestDto;
import com.louiekury.pet.pet.adapter.in.web.dto.response.PetDetailResponseDto;
import com.louiekury.pet.pet.adapter.in.web.dto.response.PetListResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pets")
public class PetController implements PetControllerDocs {

    private final PetWebAdapter petWebAdapter;

    @Override
    @GetMapping("/{petId}")
    public ResponseEntity<ApiResponse<PetDetailResponseDto>> getPet(
            @PathVariable String petId,
            @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return petWebAdapter.getPet(petId, caregiverId);
    }

    @Override
    @GetMapping
    public ResponseEntity<ApiResponse<PetListResponseDto>> getPets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size,
            @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return petWebAdapter.getPets(page, size, caregiverId);
    }

    @Override
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<PetDetailResponseDto>> createPet(
            @Valid @RequestBody CreatePetRequestDto request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return petWebAdapter.createPet(request, idempotencyKey, caregiverId);
    }
}
