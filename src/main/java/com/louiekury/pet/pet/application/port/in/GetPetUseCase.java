package com.louiekury.pet.pet.application.port.in;

import com.louiekury.pet.pet.application.port.in.dto.PetResult;

public interface GetPetUseCase {
    PetResult getPet(String id, String caregiverId);
}
