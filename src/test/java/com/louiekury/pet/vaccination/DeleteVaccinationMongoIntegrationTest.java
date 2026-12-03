package com.louiekury.pet.vaccination;

import static org.assertj.core.api.Assertions.assertThat;

import com.louiekury.pet.vaccination.adapter.out.persistence.DeleteVaccinationAdapter;
import com.louiekury.pet.vaccination.adapter.out.persistence.GetVaccinationAdapter;
import com.louiekury.pet.vaccination.adapter.out.persistence.ListVaccinationsAdapter;
import com.louiekury.pet.vaccination.adapter.out.persistence.UpdateVaccinationAdapter;
import com.mongodb.client.MongoClients;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;

@EnabledIfEnvironmentVariable(named = "PET_TEST_MONGODB_URI", matches = ".+")
class DeleteVaccinationMongoIntegrationTest {
    @Test
    void deletesOnlyMatchingOwnedLiveEntryAndPreservesOthers() {
        try (var client = MongoClients.create(System.getenv("PET_TEST_MONGODB_URI"))) {
            var mongo = new MongoTemplate(client, "vaccination_delete_" + UUID.randomUUID().toString().replace("-", ""));
            try {
                var one = new Document("vaccinationId", "v1").append("memo", "keep")
                    .append("vaccinatedOn", "2026-01-01");
                var two = new Document("vaccinationId", "v2").append("deletedAt", false).append("memo", "other")
                    .append("vaccinatedOn", "2026-01-02");
                var deleted = new Document("vaccinationId", "v3").append("deletedAt", new Date());
                var pets = mongo.getCollection("pets");
                pets.insertOne(new Document("_id", "p").append("caregiverId", "owner")
                    .append("vaccinations", List.of(one, two, deleted)));
                pets.insertOne(new Document("_id", "deleted").append("caregiverId", "owner")
                    .append("deletedAt", new Date()).append("vaccinations", List.of(one)));
                var adapter = new DeleteVaccinationAdapter(mongo);
                var now = Instant.parse("2026-12-03T00:00:00Z");
                assertThat(adapter.delete("p", "v1", "other", now)).isFalse();
                assertThat(adapter.delete("missing", "v1", "owner", now)).isFalse();
                assertThat(adapter.delete("deleted", "v1", "owner", now)).isFalse();
                assertThat(adapter.delete("p", "missing", "owner", now)).isFalse();
                assertThat(adapter.delete("p", "v3", "owner", now)).isFalse();
                assertThat(adapter.delete("p", "v1", "owner", now)).isTrue();
                assertThat(adapter.delete("p", "v1", "owner", now)).isFalse();
                assertThat(new GetVaccinationAdapter(mongo).findOwned("p", "v1", "owner")).isEmpty();
                var page = new ListVaccinationsAdapter(mongo).findOwned("p", "owner", 0, 10).orElseThrow();
                assertThat(page.getTotalElements()).isEqualTo(1);
                assertThat(page.getContent()).hasSize(1);
                assertThat(new UpdateVaccinationAdapter(mongo, Clock.systemUTC())
                    .update("p", "v1", "owner", Map.of("memo", "changed"))).isEmpty();
                var entries = pets.find(new Document("_id", "p")).first().getList("vaccinations", Document.class);
                assertThat(entries.get(0).getDate("deletedAt").toInstant()).isEqualTo(now);
                assertThat(entries.get(0).getString("memo")).isEqualTo("keep");
                assertThat(entries.get(1)).isEqualTo(two);
                assertThat(adapter.delete("p", "v2", "owner", now)).isTrue();
            } finally { mongo.getDb().drop(); }
        }
    }
}
