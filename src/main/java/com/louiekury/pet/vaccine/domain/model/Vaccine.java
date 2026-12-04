package com.louiekury.pet.vaccine.domain.model;

import java.util.UUID;

@lombok.Getter
@lombok.EqualsAndHashCode
@lombok.ToString
public class Vaccine {
    private final String vaccineNameId;
    private final String name;

    public Vaccine(String vaccineNameId, String name) {
        this.vaccineNameId = vaccineNameId;
        this.name = name;
    }

    public String vaccineNameId() {
        return vaccineNameId;
    }

    public String name() {
        return name;
    }
    public static Vaccine create(String name) {
        return new Vaccine(UUID.randomUUID().toString(), name);
    }
}
