package com.louiekury.pet.vaccine.domain.model;

import java.util.UUID;

public record Vaccine(String vaccineNameId, String name) {

    public static Vaccine create(String name) {
        return new Vaccine(UUID.randomUUID().toString(), name);
    }
}
