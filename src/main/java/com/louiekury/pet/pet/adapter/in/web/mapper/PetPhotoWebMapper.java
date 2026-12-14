package com.louiekury.pet.pet.adapter.in.web.mapper;

import com.louiekury.pet.pet.adapter.in.web.vo.MediaRefResponseVo;
import com.louiekury.pet.pet.application.port.in.dto.MediaRef;

public final class PetPhotoWebMapper {
    private PetPhotoWebMapper() {
    }

    public static MediaRefResponseVo toVo(MediaRef ref) {
        return ref == null ? null
            : new MediaRefResponseVo(ref.mediaId(), ref.fileName(), ref.contentType(), ref.fileSize(), ref.fileUrl());
    }
}
