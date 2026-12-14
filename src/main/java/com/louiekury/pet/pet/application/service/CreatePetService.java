package com.louiekury.pet.pet.application.service;

import com.louiekury.pet.pet.application.port.in.dto.MediaRef;
import com.louiekury.pet.pet.application.port.out.AttachPetPhotoPort;
import com.louiekury.pet.pet.application.port.in.dto.CreatePetCommand;
import com.louiekury.pet.pet.application.port.in.dto.PetResult;
import com.louiekury.pet.pet.application.port.in.CreatePetUseCase;
import com.louiekury.pet.pet.application.port.out.CreatePetPort;
import com.louiekury.pet.pet.application.port.out.GetPetBreedPort;
import com.louiekury.pet.pet.application.port.out.GetPetSpeciesPort;
import com.louiekury.pet.pet.domain.model.Pet;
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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CreatePetService implements CreatePetUseCase {

    private final GetPetBreedPort breedPort;
    private final GetPetSpeciesPort speciesPort;
    private final CreatePetPort insertPort;
    private final Clock clock;
    private final AttachPetPhotoPort photos;

    public CreatePetService(GetPetBreedPort breedPort, GetPetSpeciesPort speciesPort, CreatePetPort insertPort,
            Clock clock) {
        this(breedPort, speciesPort, insertPort, clock, null);
    }

    @Autowired
    public CreatePetService(GetPetBreedPort breedPort, GetPetSpeciesPort speciesPort, CreatePetPort insertPort,
            Clock clock, AttachPetPhotoPort photos) {
        this.breedPort = breedPort;
        this.speciesPort = speciesPort;
        this.insertPort = insertPort;
        this.clock = clock;
        this.photos = photos;
    }

    @Override
    public PetResult createPet(CreatePetCommand command) {

        if (command.getCaregiverId() == null || command.getCaregiverId().isBlank()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        String key = command.getIdempotencyKey();

        if (key != null && !key.matches("[A-Za-z0-9_.:-]{1,128}")) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        Instant now = clock.instant().truncatedTo(ChronoUnit.MILLIS);

        LocalDate today = now.atZone(ZoneId.of("Asia/Seoul")).toLocalDate();

        String name = command.getName() == null ? null : command.getName().strip();
        require(name != null && !name.isBlank() && name.codePointCount(0, name.length()) <= 50);

        PetSpecies species = speciesPort.getPetSpecies(command.getSpeciesId())
            .orElseThrow(() -> new BusinessException(ErrorCode.VALIDATION_ERROR));

        require(command.getBreedId() == null || !command.getBreedId().isBlank());
        require(command.getProfileMediaId() == null || !command.getProfileMediaId().isBlank());
        require("MALE".equals(command.getSex()) || "FEMALE".equals(command.getSex()));

        LocalDate birth = command.getBirth();
        require(birth == null || (birth.getYear() >= 1 && birth.getYear() <= 9999 && !birth.isAfter(today)));

        BigDecimal weight = command.getWeight();
        require(weight == null || (weight.signum() > 0 && weight.compareTo(new BigDecimal("200")) <= 0
            && weight.stripTrailingZeros().scale() <= 3));

        String owner = command.getCaregiverId();
        String photoId = command.getProfileMediaId();
        if (photoId != null) {
            if (photos == null) {
                throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE);
            }
            require(key != null && isCanonicalUuid(photoId) && isCanonicalUuid(owner));
        }

        String fingerprint = photoId == null ? null : fingerprint(name, species.getSpeciesId(),
            command.getBreedId(), photoId, birth, command.getSex(), command.getIsNeutered(),
            weight == null ? null : weight.stripTrailingZeros(), command.getBasicVaccinationCompleted());
        if (fingerprint != null) {
            PetResult prior = insertPort.findPhotoRegistration(key, owner, fingerprint).orElse(null);
            if (prior != null) {
                return prior;
            }
        }

        String petId = fingerprint == null ? UUID.randomUUID().toString()
            : UUID.nameUUIDFromBytes(("pet-photo:" + owner + ":" + key).getBytes(StandardCharsets.UTF_8)).toString();
        Pet pet = Pet.create(
            petId,
            name,
            species,
            command.getBreedId(),
            command.getProfileMediaId(),
            birth,
            command.getSex(),
            command.getIsNeutered(),
            weight,
            command.getBasicVaccinationCompleted()
        );

        PetBreed breed = null;

        if (pet.getBreedId() != null) {
            breed = breedPort.getPetBreedBySpeciesAndId(pet.getSpecies(), pet.getBreedId())
                .filter(found -> found.getSpecies().equals(pet.getSpecies())
                    && found.getBreedId().equals(pet.getBreedId()))
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDATION_ERROR));
        }

        Period age = birth == null ? null : Period.between(birth, today);
        if (photoId == null) {
            PetResult result = PetResult.of(pet, breed, now, age);
            insertPort.createPet(result, key, owner);
            return result;
        }

        MediaRef ref = photos.attach(petId, photoId, owner);
        PetResult result = PetResult.of(pet, breed, now, age, ref);
        try {
            insertPort.createPetWithPhoto(result, key, owner, fingerprint);
        } catch (BusinessException exception) {
            if (fingerprint != null && ErrorCode.IDEMPOTENCY_CONFLICT.equals(exception.getErrorCode())) {
                return insertPort.findPhotoRegistration(key, owner, fingerprint).orElseThrow(() -> exception);
            }
            throw exception;
        }
        return result;
    }

    static boolean isCanonicalUuid(String value) {
        try {
            return UUID.fromString(value).toString().equals(value);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static String fingerprint(Object... fields) {
        StringBuilder input = new StringBuilder();
        for (Object field : fields) {
            String value = Objects.toString(field, null);
            if (value == null) {
                input.append("-1:");
            } else {
                input.append(value.length()).append(':').append(value);
            }
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(input.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static void require(boolean condition) {

        if (!condition) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }
    }
}
