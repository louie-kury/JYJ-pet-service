package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.global.web.response.ApiResponse;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import com.louiekury.pet.vaccination.application.ListVaccinationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ListVaccinationsController {
    private final ListVaccinationsService service;

    @GetMapping("/api/pets/{petId}/vaccinations")
    public ApiResponse<ListVaccinationsService.Page> list(@PathVariable String petId,
            @RequestAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID) String caregiverId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "4") int size) {
        return ApiResponse.success(service.list(petId, caregiverId, page, size));
    }
}
