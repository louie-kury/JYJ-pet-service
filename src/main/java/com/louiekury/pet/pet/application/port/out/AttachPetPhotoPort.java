package com.louiekury.pet.pet.application.port.out;

import com.louiekury.pet.pet.application.port.in.dto.MediaRef;

public interface AttachPetPhotoPort {
    MediaRef attach(String petId, String mediaId, String caregiverId);
}
