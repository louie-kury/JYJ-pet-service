package com.louiekury.pet.vaccination.application.port.out.dto;

@lombok.Getter
@lombok.EqualsAndHashCode
@lombok.ToString
public class VaccineName {
    private final String vaccineNameId;
    private final String name;

    public VaccineName(String vaccineNameId, String name) {
        this.vaccineNameId = vaccineNameId;
        this.name = name;
    }

    public String vaccineNameId() {
        return vaccineNameId;
    }

    public String name() {
        return name;
    }
}
