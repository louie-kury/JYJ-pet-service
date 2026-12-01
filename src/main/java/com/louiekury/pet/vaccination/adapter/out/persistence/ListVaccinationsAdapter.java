package com.louiekury.pet.vaccination.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.ListVaccinationsPort;
import com.louiekury.pet.vaccination.application.VaccinationSummary;
import com.mongodb.MongoException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ListVaccinationsAdapter implements ListVaccinationsPort {
    private final MongoTemplate mongo;

    @Override
    public Optional<List<VaccinationSummary>> findOwned(String petId, String caregiverId) {
        try {
            Document filter = new Document("_id", petId)
                .append("caregiverId", caregiverId)
                .append("deletedAt", null);
            Document pet = mongo.getCollection("pets")
                .find(filter)
                .projection(new Document("_id", 0)
                    .append("vaccinations.vaccinationId", 1)
                    .append("vaccinations.vaccineNameId", 1)
                    .append("vaccinations.vaccineName", 1)
                    .append("vaccinations.vaccinatedOn", 1)
                    .append("vaccinations.nextVaccinationOn", 1)
                    .append("vaccinations.deletedAt", 1))
                .first();
            if (pet == null) {
                return Optional.empty();
            }

            List<Document> entries = pet.getList("vaccinations", Document.class, List.of());
            List<VaccinationSummary> results = entries.stream()
                .filter(entry -> entry.get("deletedAt") == null)
                .map(entry -> {
                    String next = entry.getString("nextVaccinationOn");
                    return VaccinationSummary.of(
                        entry.getString("vaccinationId"),
                        entry.getString("vaccineNameId"),
                        entry.getString("vaccineName"),
                        LocalDate.parse(entry.getString("vaccinatedOn")),
                        next == null ? null : LocalDate.parse(next)
                    );
                })
                .toList();
            return Optional.of(results);
        } catch (DataAccessException | MongoException e) {
            throw new BusinessException(ErrorCode.PET_QUERY_UNAVAILABLE, e);
        }
    }
}
