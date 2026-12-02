package com.louiekury.pet.pet.application.port.in;

import com.louiekury.pet.pet.application.port.in.dto.GetPetsQuery;
import com.louiekury.pet.pet.application.port.in.dto.GetPetsResult;

public interface GetPetsUseCase {

    GetPetsResult getPets(GetPetsQuery query);
}
