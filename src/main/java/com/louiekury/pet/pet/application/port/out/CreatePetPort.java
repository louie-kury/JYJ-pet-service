package com.louiekury.pet.pet.application.port.out;

import com.louiekury.pet.pet.application.port.in.dto.PetResult;

public interface CreatePetPort {

    void createPet(PetResult pet, String idempotencyKey);

    void createPet(PetResult pet, String idempotencyKey, String caregiverId);
}
