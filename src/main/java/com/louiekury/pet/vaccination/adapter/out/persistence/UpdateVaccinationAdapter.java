package com.louiekury.pet.vaccination.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.out.UpdateVaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import com.mongodb.MongoException;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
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

    @Override
    public Optional<Result> update(String petId, String vaccinationId, String caregiverId, Map<String, Object> changes) {

        Document entry = new Document("vaccinationId", vaccinationId)
            .append("deletedAt", new Document("$in", Arrays.asList(null, false)));
        Document filter = new Document("_id", petId).append("caregiverId", caregiverId).append("deletedAt", null)
            .append("vaccinations", new Document("$elemMatch", entry));
        Document set = new Document();
        changes.forEach((key, value) -> set.put("vaccinations.$." + key,
            value instanceof LocalDate date ? date.toString() : value));
        set.put("vaccinations.$.updatedAt", Date.from(clock.instant()));

        try {
            Document pet = mongo.getCollection("pets").findOneAndUpdate(filter, new Document("$set", set),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)
                    .projection(new Document("vaccinations", new Document("$elemMatch", entry))));
            if (pet == null) return Optional.empty();
            Document v = pet.getList("vaccinations", Document.class).get(0);
            String next = v.getString("nextVaccinationOn");
            return Optional.of(new Result(vaccinationId, petId, new VaccineName(v.getString("vaccineNameId"),
                v.getString("vaccineName")), LocalDate.parse(v.getString("vaccinatedOn")),
                next == null ? null : LocalDate.parse(next), v.getInteger("doseNumber"), v.getString("hospitalName"),
                v.getString("memo"), v.getDate("createdAt").toInstant(), v.getDate("updatedAt").toInstant()));
        } catch (DataAccessException | MongoException | IllegalArgumentException | NullPointerException e) {
            throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE, e);
        }
    }
}
