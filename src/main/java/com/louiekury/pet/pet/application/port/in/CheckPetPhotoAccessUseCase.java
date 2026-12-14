package com.louiekury.pet.pet.application.port.in;

public interface CheckPetPhotoAccessUseCase {
    boolean canRead(String petId, String caregiverId, String mediaId);
}
