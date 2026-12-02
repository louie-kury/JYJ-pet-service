package com.louiekury.pet.pet.application.port.in;

import com.louiekury.pet.pet.application.port.in.dto.CreatePetCommand;
import com.louiekury.pet.pet.application.port.in.dto.PetResult;

public interface CreatePetUseCase {

    PetResult createPet(CreatePetCommand command);
}
