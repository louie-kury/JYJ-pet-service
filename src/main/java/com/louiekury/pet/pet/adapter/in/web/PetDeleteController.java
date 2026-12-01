package com.louiekury.pet.pet.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@RequestMapping("/api/pets")
public class PetDeleteController {
    private final PetDeleteWebAdapter adapter;

    @Operation(summary = "반려동물 삭제")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "반려동물을 찾을 수 없음", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "인증 또는 저장 장애", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = com.louiekury.pet.global.config.ApiErrorSchema.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "성공")
    @DeleteMapping("/{petId}")
    public ResponseEntity<Void> delete(@PathVariable String petId,
            @Parameter(hidden = true) @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId) {
        return adapter.deletePet(petId, caregiverId);
    }
}
