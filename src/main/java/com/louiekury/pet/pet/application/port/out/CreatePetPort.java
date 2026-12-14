package com.louiekury.pet.pet.application.port.out;

import com.louiekury.pet.pet.application.port.in.dto.PetResult;
import java.util.Optional;

public interface CreatePetPort {

    void createPet(PetResult pet, String idempotencyKey);

    void createPet(PetResult pet, String idempotencyKey, String caregiverId);

    void createPetWithPhoto(PetResult pet, String idempotencyKey, String caregiverId, String fingerprint);

    Optional<PetResult> findPhotoRegistration(String idempotencyKey, String caregiverId, String fingerprint);
}
