package com.louiekury.pet.vaccination.application.port.out;

import java.time.Instant;

public interface DeleteVaccinationPort {
    boolean delete(String petId, String vaccinationId, String caregiverId, Instant deletedAt);
}
