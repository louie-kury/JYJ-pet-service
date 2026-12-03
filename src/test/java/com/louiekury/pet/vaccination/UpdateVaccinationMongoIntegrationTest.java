package com.louiekury.pet.vaccination;

import static org.assertj.core.api.Assertions.assertThat;

import com.louiekury.pet.vaccination.adapter.out.persistence.UpdateVaccinationAdapter;
import com.mongodb.client.MongoClients;
import java.time.Clock;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;

@EnabledIfEnvironmentVariable(named = "PET_TEST_MONGODB_URI", matches = ".+")
class UpdateVaccinationMongoIntegrationTest {
    @Test
    void updatesOnlyTheRequestedLiveOwnedEntry() {
        try (var client = MongoClients.create(System.getenv("PET_TEST_MONGODB_URI"))) {
            var mongo = new MongoTemplate(client, "vaccination_update_" + UUID.randomUUID().toString().replace("-", ""));
            try {
                var live = new Document("vaccinationId", "v1").append("vaccineNameId", "n1")
                    .append("vaccineName", "접종명").append("vaccinatedOn", "2025-01-01")
                    .append("memo", "메모").append("createdAt", new Date()).append("updatedAt", new Date());
                var deleted = new Document(live).append("vaccinationId", "v2").append("deletedAt", new Date());
                mongo.getCollection("pets").insertOne(new Document("_id", "p").append("caregiverId", "owner")
                    .append("vaccinations", List.of(live, deleted)));
                mongo.getCollection("pets").insertOne(new Document("_id", "deleted").append("caregiverId", "owner")
                    .append("deletedAt", new Date()).append("vaccinations", List.of(live)));
                var adapter = new UpdateVaccinationAdapter(mongo, Clock.systemUTC());
                assertThat(adapter.update("p", "v1", "other", Map.of("memo", "x"))).isEmpty();
                assertThat(adapter.update("p", "v2", "owner", Map.of("memo", "x"))).isEmpty();
                assertThat(adapter.update("p", "missing", "owner", Map.of("memo", "x"))).isEmpty();
                assertThat(adapter.update("deleted", "v1", "owner", Map.of("memo", "x"))).isEmpty();
                Map<String, Object> changes = new HashMap<>(); changes.put("memo", null);
                var result = adapter.update("p", "v1", "owner", changes).orElseThrow();
                assertThat(result.memo()).isNull();
                assertThat(result.vaccineName().name()).isEqualTo("접종명");
                assertThat(result.vaccinatedOn()).hasToString("2025-01-01");
                var saved = mongo.getCollection("pets").find(new Document("_id", "p")).first();
                assertThat(saved.getList("vaccinations", Document.class).get(1).getString("memo")).isEqualTo("메모");
            } finally { mongo.getDb().drop(); }
        }
    }
}
