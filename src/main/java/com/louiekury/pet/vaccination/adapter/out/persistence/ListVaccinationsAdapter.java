package com.louiekury.pet.vaccination.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.out.ListVaccinationsPort;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccinationSummary;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccinationPage;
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
    public Optional<VaccinationPage> findOwned(String petId, String caregiverId, int page, int size) {
        long offset = (long) page * size;
        try {
            Document filter = new Document("_id", petId)
                .append("caregiverId", caregiverId)
                .append("deletedAt", null);
            Document liveEntries = new Document("$filter", new Document("input",
                new Document("$ifNull", List.of("$vaccinations", List.of())))
                .append("as", "entry")
                .append("cond", new Document("$eq", List.of(
                    new Document("$ifNull", List.of("$$entry.deletedAt", false)), false
                ))));
            Document sorted = new Document("$sortArray", new Document("input", "$entries")
                .append("sortBy", new Document("vaccinatedOn", -1).append("vaccinationId", 1)));
            Document selected = new Document("$cond", List.of(
                new Document("$gte", List.of(offset, new Document("$size", "$entries"))),
                List.of(),
                new Document("$slice", List.of(sorted, (int) Math.min(offset, Integer.MAX_VALUE), size))
            ));
            Document pet = mongo.getCollection("pets").aggregate(List.of(
                new Document("$match", filter),
                new Document("$project", new Document("entries", liveEntries)),
                new Document("$project", new Document("_id", 0)
                    .append("total", new Document("$size", "$entries"))
                    .append("entries", selected)),
                new Document("$project", new Document("total", 1)
                    .append("entries.vaccinationId", 1)
                    .append("entries.vaccineNameId", 1)
                    .append("entries.vaccineName", 1)
                    .append("entries.vaccinatedOn", 1)
                    .append("entries.nextVaccinationOn", 1))
            )).first();
            if (pet == null) {
                return Optional.empty();
            }

            List<VaccinationSummary> results = pet.getList("entries", Document.class, List.of()).stream()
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
            int total = ((Number) pet.get("total")).intValue();
            int totalPages = (int) (((long) total + size - 1) / size);
            return Optional.of(VaccinationPage.of(
                results,
                page,
                size,
                total,
                totalPages,
                offset + results.size() < total
            ));
        } catch (DataAccessException | MongoException e) {
            throw new BusinessException(ErrorCode.PET_QUERY_UNAVAILABLE, e);
        }
    }
}
