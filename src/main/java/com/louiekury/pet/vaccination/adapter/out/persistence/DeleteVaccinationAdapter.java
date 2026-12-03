package com.louiekury.pet.vaccination.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.out.DeleteVaccinationPort;
import com.mongodb.MongoException;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class DeleteVaccinationAdapter implements DeleteVaccinationPort {

    private final MongoTemplate mongo;

    @Override
    public boolean delete(String petId, String vaccinationId, String caregiverId, Instant deletedAt) {

        Document entry = new Document("vaccinationId", vaccinationId)
            .append("deletedAt", new Document("$in", Arrays.asList(null, false)));
        Document filter = new Document("_id", petId).append("caregiverId", caregiverId)
            .append("deletedAt", null).append("vaccinations", new Document("$elemMatch", entry));

        try {
            return mongo.getCollection("pets").updateOne(filter,
                new Document("$set", new Document("vaccinations.$.deletedAt", Date.from(deletedAt))))
                .getMatchedCount() == 1;
        } catch (DataAccessException | MongoException e) {
            throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE, e);
        }
    }
}
