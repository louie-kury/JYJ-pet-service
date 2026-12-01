package com.louiekury.pet.vaccination.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.CreateVaccinationService.VaccineName;
import com.louiekury.pet.vaccination.application.ListVaccinationsService.ListVaccinationsPort;
import com.louiekury.pet.vaccination.application.ListVaccinationsService.Summary;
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
    public Optional<List<Summary>> findOwned(String petId, String caregiverId) {
        try {
            Document pet = mongo.getCollection("pets").find(new Document("_id", petId)
                .append("caregiverId", caregiverId).append("deletedAt", null))
                .projection(new Document("vaccinations", 1)).first();
            if (pet == null) return Optional.empty();
            List<Document> entries = pet.getList("vaccinations", Document.class, List.of());
            return Optional.of(entries.stream().filter(entry -> entry.get("deletedAt") == null).map(entry -> {
                String next = entry.getString("nextVaccinationOn");
                return new Summary(entry.getString("vaccinationId"),
                    new VaccineName(entry.getString("vaccineNameId"), entry.getString("vaccineName")),
                    LocalDate.parse(entry.getString("vaccinatedOn")), next == null ? null : LocalDate.parse(next));
            }).toList());
        } catch (DataAccessException | MongoException e) {
            throw new BusinessException(ErrorCode.PET_QUERY_UNAVAILABLE, e);
        }
    }
}
