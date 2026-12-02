package com.louiekury.pet.vaccination.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.service.CreateVaccinationService.Result;
import com.louiekury.pet.vaccination.application.service.CreateVaccinationService.VaccineName;
import com.louiekury.pet.vaccination.application.port.out.VaccinationPort;
import com.mongodb.MongoException;
import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class VaccinationPersistenceAdapter implements VaccinationPort {
    private final MongoTemplate mongo;
    private final JdbcTemplate jdbc;

    private Query eligible(String petId, String caregiverId) {
        return Query.query(Criteria.where("_id").is(petId).and("caregiverId").is(caregiverId)
            .and("deletedAt").is(null));
    }

    @Override
    public boolean isOwnedPet(String petId, String caregiverId) {
        try { return mongo.exists(eligible(petId, caregiverId), "pets"); }
        catch (DataAccessException | MongoException e) { throw new BusinessException(ErrorCode.PET_QUERY_UNAVAILABLE, e); }
    }

    @Override
    public Optional<VaccineName> findVaccineName(String id) {
        try {
            return jdbc.query("SELECT uuid, name FROM vaccine WHERE uuid = ?",
                (row, index) -> new VaccineName(row.getString("uuid"), row.getString("name")), id)
                .stream().findFirst();
        } catch (DataAccessException e) { throw new BusinessException(ErrorCode.VACCINE_QUERY_UNAVAILABLE, e); }
    }

    @Override
    public Optional<SavedRequest> findRequest(String petId, String caregiverId, String key) {
        try {
            Document filter = new Document("_id", petId).append("caregiverId", caregiverId).append("deletedAt", null);
            Document match = new Document("caregiverId", caregiverId).append("key", key);
            Document pet = mongo.getCollection("pets").find(filter)
                .projection(new Document("vaccinationRequests", new Document("$elemMatch", match))).first();
            if (pet == null || pet.getList("vaccinationRequests", Document.class) == null) return Optional.empty();
            Document record = pet.getList("vaccinationRequests", Document.class).get(0);
            Document saved = record.get("response", Document.class);
            String next = saved.getString("nextVaccinationOn");
            Result result = new Result(saved.getString("vaccinationId"), petId,
                new VaccineName(saved.getString("vaccineNameId"), saved.getString("vaccineName")),
                LocalDate.parse(saved.getString("vaccinatedOn")), next == null ? null : LocalDate.parse(next),
                saved.getInteger("doseNumber"), saved.getString("hospitalName"), saved.getString("memo"),
                saved.getDate("createdAt").toInstant(), saved.getDate("updatedAt").toInstant());
            String requestedId = record.getString("requestVaccineNameId");
            return Optional.of(new SavedRequest(result, requestedId == null ? result.vaccineName().vaccineNameId() : requestedId));
        } catch (DataAccessException | MongoException | IllegalArgumentException | NullPointerException e) {
            throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE, e);
        }
    }

    @Override
    public boolean saveIfOwned(Result result, String caregiverId, String key, String requestVaccineNameId) {
        Document data = new Document("vaccinationId", result.vaccinationId())
            .append("vaccineNameId", result.vaccineName().vaccineNameId())
            .append("vaccineName", result.vaccineName().name())
            .append("vaccinatedOn", result.vaccinatedOn().toString())
            .append("nextVaccinationOn", result.nextVaccinationOn() == null ? null : result.nextVaccinationOn().toString())
            .append("doseNumber", result.doseNumber()).append("hospitalName", result.hospitalName())
            .append("memo", result.memo()).append("createdAt", Date.from(result.createdAt()))
            .append("updatedAt", Date.from(result.updatedAt())).append("deletedAt", null);
        try {
            Query query = eligible(result.petId(), caregiverId);
            Update update = new Update().push("vaccinations", data);
            if (key != null) {
                query.addCriteria(Criteria.where("vaccinationRequests").not().elemMatch(
                    Criteria.where("caregiverId").is(caregiverId).and("key").is(key)));
                update.push("vaccinationRequests", new Document("caregiverId", caregiverId).append("key", key)
                    .append("requestVaccineNameId", requestVaccineNameId).append("response", new Document(data)));
            }
            return mongo.updateFirst(query, update, "pets").getMatchedCount() == 1;
        } catch (DataAccessException | MongoException e) { throw new BusinessException(ErrorCode.PERSISTENCE_UNAVAILABLE, e); }
    }
}
