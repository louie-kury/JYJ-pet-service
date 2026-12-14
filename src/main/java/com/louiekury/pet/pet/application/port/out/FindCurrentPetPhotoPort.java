package com.louiekury.pet.pet.application.port.out;

public interface FindCurrentPetPhotoPort {
    boolean exists(String petId, String caregiverId, String mediaId);
}
