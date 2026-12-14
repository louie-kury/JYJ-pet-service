package com.louiekury.pet.pet.adapter.in.web.dto.response;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class ProfileMediaResponse {

    private final String mediaId;

    public static ProfileMediaResponse of(String mediaId) {
        if (mediaId == null || mediaId.isBlank()) {
            return null;
        }
        return new ProfileMediaResponse(mediaId);
    }
}
