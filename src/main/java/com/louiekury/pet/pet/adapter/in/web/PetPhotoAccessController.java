package com.louiekury.pet.pet.adapter.in.web;

import com.louiekury.pet.global.security.PetMediaTokens;
import com.louiekury.pet.pet.application.port.in.CheckPetPhotoAccessUseCase;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
public class PetPhotoAccessController {
    private final PetMediaTokens tokens;
    private final CheckPetPhotoAccessUseCase access;

    public PetPhotoAccessController(PetMediaTokens tokens, CheckPetPhotoAccessUseCase access) {
        this.tokens = tokens;
        this.access = access;
    }

    @GetMapping("/api/internal/pets/{petId}/photos/{mediaId}/access")
    public ResponseEntity<Void> check(@PathVariable UUID petId, @PathVariable UUID mediaId,
            HttpServletRequest request) {
        tokens.requireMedia(singleHeader(request, "X-Internal-Token"));
        String viewer = singleHeader(request, "X-Account-Id");
        if (viewer == null || !viewer.matches("[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}")) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return (access.canRead(petId.toString(), viewer, mediaId.toString())
            ? ResponseEntity.noContent() : ResponseEntity.notFound()).cacheControl(CacheControl.noStore()).build();
    }

    private static String singleHeader(HttpServletRequest request, String name) {
        Enumeration<String> values = request.getHeaders(name);
        if (values == null || !values.hasMoreElements()) {
            return null;
        }
        String value = values.nextElement();
        return values.hasMoreElements() || value.indexOf(',') >= 0 ? null : value;
    }
}
