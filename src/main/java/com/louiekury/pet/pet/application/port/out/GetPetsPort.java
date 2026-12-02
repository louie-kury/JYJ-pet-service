package com.louiekury.pet.pet.application.port.out;

import com.louiekury.pet.pet.application.port.in.dto.GetPetsQuery;
import com.louiekury.pet.pet.application.port.out.dto.PetListPage;

public interface GetPetsPort {

    PetListPage getPets(GetPetsQuery query);
}
