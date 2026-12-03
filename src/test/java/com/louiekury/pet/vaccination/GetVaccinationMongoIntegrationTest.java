package com.louiekury.pet.vaccination;

import static org.assertj.core.api.Assertions.assertThat;

import com.louiekury.pet.vaccination.adapter.out.persistence.GetVaccinationAdapter;
import com.mongodb.client.MongoClients;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;

@EnabledIfEnvironmentVariable(named = "PET_TEST_MONGODB_URI", matches = ".+")
class GetVaccinationMongoIntegrationTest {
    @Test
    void selectsOnlyLiveEntryOfOwnedLivePet() {
        try (var client = MongoClients.create(System.getenv("PET_TEST_MONGODB_URI"))) {
            var mongo = new MongoTemplate(client, "vaccination_detail_test_" + UUID.randomUUID().toString().replace("-", ""));
            try {
                var live = new Document("vaccinationId", "v1").append("vaccineNameId", "n1")
                    .append("vaccineName", "광견병").append("vaccinatedOn", "2024-01-01")
                    .append("doseNumber", 2).append("hospitalName", "병원").append("memo", "메모")
                    .append("createdAt", new Date(0)).append("updatedAt", new Date(1000));
                var deleted = new Document(live).append("vaccinationId", "v2").append("deletedAt", new Date());
                mongo.getCollection("pets").insertOne(new Document("_id", "pet").append("caregiverId", "owner")
                    .append("vaccinations", List.of(deleted, live, new Document(live).append("vaccinationId", "v3").append("deletedAt", false))));
                mongo.getCollection("pets").insertOne(new Document("_id", "deleted").append("caregiverId", "owner")
                    .append("deletedAt", new Date()).append("vaccinations", List.of(live)));
                mongo.getCollection("pets").insertOne(new Document("_id", "otherPet").append("caregiverId", "owner")
                    .append("vaccinations", List.of(deleted)));
                var adapter = new GetVaccinationAdapter(mongo);
                var result = adapter.findOwned("pet", "v1", "owner").orElseThrow();
                assertThat(result.vaccineName().name()).isEqualTo("광견병");
                assertThat(result.doseNumber()).isEqualTo(2);
                assertThat(result.hospitalName()).isEqualTo("병원");
                assertThat(result.memo()).isEqualTo("메모");
                assertThat(result.nextVaccinationOn()).isNull();
                assertThat(result.createdAt()).isEqualTo(new Date(0).toInstant());
                assertThat(adapter.findOwned("pet", "v1", "other")).isEmpty();
                assertThat(adapter.findOwned("deleted", "v1", "owner")).isEmpty();
                assertThat(adapter.findOwned("pet", "v2", "owner")).isEmpty();
                assertThat(adapter.findOwned("pet", "v3", "owner")).isPresent();
                assertThat(adapter.findOwned("otherPet", "v1", "owner")).isEmpty();
                assertThat(adapter.findOwned("missing", "v1", "owner")).isEmpty();
            } finally {
                mongo.getDb().drop();
            }
        }
    }
}
