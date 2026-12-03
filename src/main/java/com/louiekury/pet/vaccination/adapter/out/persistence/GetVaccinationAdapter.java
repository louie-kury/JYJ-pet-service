package com.louiekury.pet.vaccination.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.out.GetVaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import com.mongodb.MongoException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class GetVaccinationAdapter implements GetVaccinationPort {

    private final MongoTemplate mongo;

    @Override
    public Optional<Result> findOwned(String petId, String vaccinationId, String caregiverId) {
        try {
            Document entry = new Document("vaccinationId", vaccinationId).append("deletedAt", new Document("$in", Arrays.asList(null, false)));
            Document filter = new Document("_id", petId).append("caregiverId", caregiverId)
                .append("deletedAt", null).append("vaccinations", new Document("$elemMatch", entry));
            Document pet = mongo.getCollection("pets").find(filter)
                .projection(new Document("vaccinations", new Document("$elemMatch", entry))).first();
            if (pet == null) return Optional.empty();
            Document saved = pet.getList("vaccinations", Document.class).get(0);
            String next = saved.getString("nextVaccinationOn");
            return Optional.of(new Result(saved.getString("vaccinationId"), petId,
                new VaccineName(saved.getString("vaccineNameId"), saved.getString("vaccineName")),
                LocalDate.parse(saved.getString("vaccinatedOn")), next == null ? null : LocalDate.parse(next),
                saved.getInteger("doseNumber"), saved.getString("hospitalName"), saved.getString("memo"),
                saved.getDate("createdAt").toInstant(), saved.getDate("updatedAt").toInstant()));
        } catch (DataAccessException | MongoException | IllegalArgumentException | NullPointerException
                | DateTimeException | ClassCastException e) {
            throw new BusinessException(ErrorCode.PET_QUERY_UNAVAILABLE, e);
        }
    }
}
