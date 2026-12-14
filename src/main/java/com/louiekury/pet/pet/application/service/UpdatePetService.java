package com.louiekury.pet.pet.application.service;

import com.louiekury.pet.pet.application.port.in.dto.MediaRef;
import com.louiekury.pet.pet.application.port.out.AttachPetPhotoPort;
import com.louiekury.pet.pet.application.port.in.dto.PetResult;
import com.louiekury.pet.pet.application.port.in.UpdatePetUseCase;
import com.louiekury.pet.pet.application.port.out.GetPetBreedPort;
import com.louiekury.pet.pet.application.port.out.GetPetSpeciesPort;
import com.louiekury.pet.pet.application.port.out.UpdatePetPort;
import com.louiekury.pet.pet.domain.model.PetBreed;
import com.louiekury.pet.pet.domain.model.PetSpecies;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UpdatePetService implements UpdatePetUseCase {

    private final UpdatePetPort port;
    private final GetPetBreedPort breedPort;
    private final GetPetSpeciesPort speciesPort;
    private final Clock clock;
    private final AttachPetPhotoPort photos;

    public UpdatePetService(UpdatePetPort port, GetPetBreedPort breedPort, GetPetSpeciesPort speciesPort,
            Clock clock) {
        this(port, breedPort, speciesPort, clock, null);
    }

    @Autowired
    public UpdatePetService(UpdatePetPort port, GetPetBreedPort breedPort, GetPetSpeciesPort speciesPort,
            Clock clock, AttachPetPhotoPort photos) {
        this.port = port;
        this.breedPort = breedPort;
        this.speciesPort = speciesPort;
        this.clock = clock;
        this.photos = photos;
    }

    @Override
    public PetResult updatePet(String id, Map<String, Object> changes, String caregiverId) {

        if (caregiverId == null || caregiverId.isBlank()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        if (changes.isEmpty()) {
            throw new BusinessException(ErrorCode.EMPTY_UPDATE);
        }

        boolean touchesPhoto = changes.containsKey("profileMediaId");
        MediaRef attachedPhoto = null;
        String originalPhotoId = null;

        for (int attempt = 0; attempt < 3; attempt++) {
            UpdatePetPort.Data old = port.find(id, changes, caregiverId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
            Instant now = clock.instant().truncatedTo(ChronoUnit.MILLIS);

            if (!now.isAfter(old.getUpdatedAt())) {
                now = old.getUpdatedAt().plusMillis(1);
            }

            LocalDate today = now.atZone(ZoneId.of("Asia/Seoul")).toLocalDate();
            String name = (String) changes.getOrDefault("name", old.getName());
            name = name == null ? null : name.strip();
            require(name != null && !name.isBlank() && name.codePointCount(0, name.length()) <= 50);

            String speciesId = (String) changes.getOrDefault("speciesId", old.getSpeciesId());
            PetSpecies species = speciesPort.getPetSpecies(speciesId)
                .orElseThrow(() -> new BusinessException(changes.containsKey("speciesId")
                    ? ErrorCode.VALIDATION_ERROR : ErrorCode.REFERENCE_DATA_UNAVAILABLE));

            String breedId = (String) changes.getOrDefault("breedId", old.getBreedId());
            require(breedId == null || !breedId.isBlank());

            String media = (String) changes.getOrDefault("profileMediaId", old.getProfileMediaId());
            require(media == null || !media.isBlank());
            if (media != null && photos == null) {
                throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE);
            }
            if (attempt == 0) {
                originalPhotoId = old.getProfileMediaId();
            } else if (touchesPhoto && !Objects.equals(originalPhotoId, old.getProfileMediaId())
                    && !Objects.equals(media, old.getProfileMediaId())) {
                throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE);
            }

            String sex = (String) changes.getOrDefault("sex", old.getSex());
            require("MALE".equals(sex) || "FEMALE".equals(sex));

            LocalDate birth = (LocalDate) changes.getOrDefault("birth", old.getBirth());
            require(birth == null || (birth.getYear() >= 1 && birth.getYear() <= 9999 && !birth.isAfter(today)));

            BigDecimal weight = (BigDecimal) changes.getOrDefault("weight", old.getWeight());
            require(weight == null || (weight.signum() > 0 && weight.compareTo(new BigDecimal("200")) <= 0
                && weight.stripTrailingZeros().scale() <= 3));

            String breedName = old.getBreedName();

            if (breedId == null) {
                breedName = null;
            } else if (!Objects.equals(speciesId, old.getSpeciesId()) || !Objects.equals(breedId, old.getBreedId())) {
                PetBreed breed = breedPort.getPetBreedBySpeciesAndId(species, breedId)
                    .filter(found -> found.getSpecies().equals(species) && found.getBreedId().equals(breedId))
                    .orElseThrow(() -> new BusinessException(ErrorCode.VALIDATION_ERROR));
                breedName = breed.getName();
            } else if (breedName == null) {
                throw new BusinessException(ErrorCode.REFERENCE_DATA_UNAVAILABLE);
            }

            if (changes.containsKey("name")) {
                changes.put("name", name);
            }
            MediaRef ref = old.getProfileMedia();
            if (touchesPhoto) {
                if (media == null) {
                    ref = null;
                } else if (!media.equals(old.getProfileMediaId()) || ref == null) {
                    require(CreatePetService.isCanonicalUuid(id) && CreatePetService.isCanonicalUuid(media)
                        && CreatePetService.isCanonicalUuid(caregiverId));
                    if (attachedPhoto == null) {
                        attachedPhoto = photos.attach(id, media, caregiverId);
                    }
                    ref = attachedPhoto;
                }
            }

            boolean updated = touchesPhoto && photos != null
                ? port.updatePhoto(old, changes, now, caregiverId, ref)
                : port.update(old, changes, now, caregiverId);
            if (updated) {
                Boolean neutered = (Boolean) changes.getOrDefault("isNeutered", old.getNeutered());
                Boolean vaccination = (Boolean) changes.getOrDefault("basicVaccinationCompleted", old.getVaccination());
                return PetResult.updated(id, name, species, breedId, breedName, birth,
                    birth == null ? null : Period.between(birth, today), sex, neutered, weight,
                    vaccination, old.getCreatedAt(), now, ref);
            }
        }

        if (port.find(id, changes, caregiverId).isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE);
    }

    private static void require(boolean condition) {
        if (!condition) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }
    }
}
