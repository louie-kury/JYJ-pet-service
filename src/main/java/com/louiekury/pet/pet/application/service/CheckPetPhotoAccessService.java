package com.louiekury.pet.pet.application.service;

import com.louiekury.pet.pet.application.port.in.CheckPetPhotoAccessUseCase;
import com.louiekury.pet.pet.application.port.out.FindCurrentPetPhotoPort;
import org.springframework.stereotype.Service;

@Service
public class CheckPetPhotoAccessService implements CheckPetPhotoAccessUseCase {
    private final FindCurrentPetPhotoPort photos;

    public CheckPetPhotoAccessService(FindCurrentPetPhotoPort photos) {
        this.photos = photos;
    }

    @Override
    public boolean canRead(String petId, String caregiverId, String mediaId) {
        return photos.exists(petId, caregiverId, mediaId);
    }
}
