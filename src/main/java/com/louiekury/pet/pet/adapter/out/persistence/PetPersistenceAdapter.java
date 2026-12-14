package com.louiekury.pet.pet.adapter.out.persistence;

import com.louiekury.pet.pet.application.port.in.dto.PetResult;
import com.louiekury.pet.pet.application.port.out.CreatePetPort;
import com.louiekury.pet.pet.domain.model.PetSpecies;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;
import java.util.ArrayList;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.bson.types.Decimal128;
import lombok.RequiredArgsConstructor;
import org.bson.BsonDocument;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PetPersistenceAdapter implements CreatePetPort {

    public static final String REQUEST_KEY_INDEX = "registration_request_key_unique";
    private final MongoTemplate mongoTemplate;

    @Override
    public void createPet(PetResult result, String idempotencyKey) {
        createPet(result, idempotencyKey, null);
    }

    @Override
    public void createPet(PetResult result, String idempotencyKey, String caregiverId) {
        insert(result, idempotencyKey, caregiverId, null);
    }

    @Override
    public void createPetWithPhoto(PetResult result, String idempotencyKey, String caregiverId, String fingerprint) {
        insert(result, idempotencyKey, caregiverId, fingerprint);
    }

    private void insert(PetResult result, String idempotencyKey, String caregiverId, String fingerprint) {
        try {
            mongoTemplate.execute(PetMongoDocument.class, collection -> {
                if (idempotencyKey != null) {
                    verifyRequestKeyIndex(collection.listIndexes().into(new ArrayList<>()));
                }
                Document document = new Document();
                PetMongoDocument pet = PetMongoDocument.from(result, idempotencyKey, caregiverId);
                if (fingerprint != null) {
                    pet.getRegistration().put("requestFingerprint", fingerprint);
                }
                mongoTemplate.getConverter().write(pet, document);
                // 감사 시각과 완료 스냅샷을 같은 시각으로 준비해 한 번에 저장한다.
                // MongoTemplate.insert의 감사 콜백이 시각을 다시 생성하지 않도록 명시적 insert를 사용한다.
                try {
                    if (!collection.insertOne(document).wasAcknowledged()) {
                        throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE);
                    }
                } catch (MongoWriteException exception) {
                    if (idempotencyKey != null && exception.getError().getCode() == 11000
                            && (isRequestKeyViolation(exception) || fingerprint != null
                                && collection.find(new Document("_id", result.getPetId())
                                    .append("registration.requestKey", idempotencyKey)).first() != null)) {
                        throw new BusinessException(ErrorCode.IDEMPOTENCY_CONFLICT);
                    }
                    throw exception;
                }
                return null;
            });
        } catch (DataAccessException | MongoException exception) {
            throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE, exception);
        }
    }

    @Override
    public Optional<PetResult> findPhotoRegistration(String idempotencyKey, String caregiverId, String fingerprint) {
        try {
            Query query = Query.query(Criteria.where("registration.requestKey").is(idempotencyKey));
            query.fields().include("caregiverId", "registration");
            List<Document> matches = mongoTemplate.find(query.limit(2), Document.class, "pets");
            if (matches.isEmpty()) {
                return Optional.empty();
            }
            if (matches.size() != 1) {
                throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE);
            }
            Document pet = matches.get(0);
            Document registration = pet.get("registration", Document.class);
            if (!caregiverId.equals(pet.getString("caregiverId"))
                    || !fingerprint.equals(registration.getString("requestFingerprint"))) {
                throw new BusinessException(ErrorCode.IDEMPOTENCY_CONFLICT);
            }
            return Optional.of(restore(registration.get("responseSnapshot", Document.class)));
        } catch (DataAccessException | MongoException | ClassCastException exception) {
            throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE, exception);
        }
    }

    private static PetResult restore(Document snapshot) {
        Document species = snapshot.get("species", Document.class);
        Document breed = snapshot.get("breed", Document.class);
        Document age = snapshot.get("age", Document.class);
        String birthday = snapshot.getString("birth");
        Decimal128 weight = snapshot.get("weight", Decimal128.class);
        return PetResult.restored(snapshot.getString("petId"), snapshot.getString("name"),
            new PetSpecies(species.getString("speciesId"), species.getString("name")),
            breed == null ? null : breed.getString("breedId"), breed == null ? null : breed.getString("name"),
            birthday == null ? null : LocalDate.parse(birthday), age == null ? null : age.getInteger("years"),
            age == null ? null : age.getInteger("months"), snapshot.getString("sex"), snapshot.getBoolean("isNeutered"),
            weight == null ? null : weight.bigDecimalValue(), snapshot.getBoolean("basicVaccinationCompleted"),
            toInstant(snapshot.get("createdAt")), toInstant(snapshot.get("updatedAt")), MediaRefDocument.read(snapshot));
    }

    private static Instant toInstant(Object value) {
        if (value instanceof Date date) {
            return date.toInstant();
        }
        if (value instanceof Instant instant) {
            return instant;
        }
        throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE);
    }

    private void verifyRequestKeyIndex(List<Document> indexes) {

        Document expectedKey = new Document("registration.requestKey", 1);
        Document expectedFilter = new Document("registration.requestKey", new Document("$type", "string"));

        boolean ready = indexes.stream().anyMatch(index -> REQUEST_KEY_INDEX.equals(index.getString("name"))
            && Boolean.TRUE.equals(index.getBoolean("unique"))
            && expectedKey.equals(index.get("key"))
            && expectedFilter.equals(index.get("partialFilterExpression"))
            && !Boolean.TRUE.equals(index.getBoolean("sparse")));

        if (!ready) {
            throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE);
        }
    }

    private boolean isRequestKeyViolation(MongoWriteException exception) {

        BsonDocument details = exception.getError().getDetails();

        if (details != null && details.containsKey("keyPattern")) {
            return details.getDocument("keyPattern").equals(
                BsonDocument.parse("{\"registration.requestKey\":1}"));
        }

        return exception.getError().getMessage().contains("index: " + REQUEST_KEY_INDEX + " dup key");
    }
}
