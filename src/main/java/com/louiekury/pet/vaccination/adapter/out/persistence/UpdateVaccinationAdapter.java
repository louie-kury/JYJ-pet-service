package com.louiekury.pet.vaccination.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.out.UpdateVaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import com.mongodb.MongoException;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UpdateVaccinationAdapter implements UpdateVaccinationPort {

    private final MongoTemplate mongo;
    private final Clock clock;

    private Document entryFilter(String vaccinationId) {
        return new Document("vaccinationId", vaccinationId)
            .append("deletedAt", new Document("$in", Arrays.asList(null, false)));
    }

    private Document petFilter(String petId, String caregiverId, Object entry) {
        return new Document("_id", petId).append("caregiverId", caregiverId).append("deletedAt", null)
            .append("vaccinations", entry);
    }

    @Override
    public boolean exists(String petId, String vaccinationId, String caregiverId) {
        try {
            return mongo.getCollection("pets").find(petFilter(petId, caregiverId,
                new Document("$elemMatch", entryFilter(vaccinationId)))).first() != null;
        } catch (DataAccessException | MongoException e) {
            throw new BusinessException(ErrorCode.PET_QUERY_UNAVAILABLE, e);
        }
    }

    @Override
    public Optional<Result> update(String petId, String vaccinationId, String caregiverId, Map<String, Object> changes) {
        Document entry = entryFilter(vaccinationId);
        try {
            for (int attempt = 0; attempt < 3; attempt++) {
                Document pet = mongo.getCollection("pets").find(petFilter(petId, caregiverId,
                    new Document("$elemMatch", entry)))
                    .projection(new Document("vaccinations", new Document("$elemMatch", entry))).first();
                if (pet == null) return Optional.empty();
                Document original = pet.getList("vaccinations", Document.class).get(0);
                Document updated = new Document(original);
                changes.forEach((key, value) -> updated.put(key, value instanceof LocalDate date ? date.toString() : value));
                updated.put("updatedAt", Date.from(clock.instant()));

                String next = updated.getString("nextVaccinationOn");
                Result result = new Result(Objects.requireNonNull(updated.getString("vaccinationId")), petId,
                    new VaccineName(Objects.requireNonNull(updated.getString("vaccineNameId")),
                        Objects.requireNonNull(updated.getString("vaccineName"))),
                    LocalDate.parse(updated.getString("vaccinatedOn")), next == null ? null : LocalDate.parse(next),
                    updated.getInteger("doseNumber"), updated.getString("hospitalName"), updated.getString("memo"),
                    updated.getDate("createdAt").toInstant(), updated.getDate("updatedAt").toInstant());
                Document set = new Document();
                changes.forEach((key, value) -> set.put("vaccinations.$." + key,
                    value instanceof LocalDate date ? date.toString() : value));
                set.put("vaccinations.$.updatedAt", updated.getDate("updatedAt"));
                if (mongo.getCollection("pets").updateOne(petFilter(petId, caregiverId, original),
                    new Document("$set", set)).getMatchedCount() == 1) return Optional.of(result);
            }
            throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE);
        } catch (DataAccessException | MongoException | IllegalArgumentException | NullPointerException
                | DateTimeException | ClassCastException e) {
            throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE, e);
        }
    }
}
