package com.louiekury.pet.vaccination;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.vaccination.adapter.out.persistence.ListVaccinationsAdapter;
import com.louiekury.pet.vaccination.application.ListVaccinationsService;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import java.util.List;
import java.util.UUID;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;

@EnabledIfEnvironmentVariable(named = "PET_TEST_MONGODB_URI", matches = ".+")
class ListVaccinationsMongoIntegrationTest {
    @Test
    void readsOnlyLiveVaccinationsOfOwnedLivePet() {
        try (MongoClient client = MongoClients.create(System.getenv("PET_TEST_MONGODB_URI"))) {
            String databaseName = "vaccination_list_test_" + UUID.randomUUID().toString().replace("-", "");
            MongoTemplate mongo = new MongoTemplate(client, databaseName);
            try {
                Document live = new Document("vaccinationId", "v1")
                    .append("vaccineNameId", "name1")
                    .append("vaccineName", "광견병")
                    .append("vaccinatedOn", "2024-01-01");
                Document deleted = new Document(live)
                    .append("vaccinationId", "v2")
                    .append("deletedAt", new java.util.Date());
                mongo.getCollection("pets").insertOne(new Document("_id", "pet")
                    .append("caregiverId", "owner")
                    .append("vaccinations", List.of(live, deleted)));
                mongo.getCollection("pets").insertOne(new Document("_id", "deleted")
                    .append("caregiverId", "owner")
                    .append("deletedAt", new java.util.Date())
                    .append("vaccinations", List.of(live)));
                var service = new ListVaccinationsService(new ListVaccinationsAdapter(mongo));
                var result = service.getVaccinations("pet", "owner", 0, 4);
                assertThat(result.getContent()).hasSize(1);
                assertThat(result.getContent().get(0).getVaccineName()).isEqualTo("광견병");
                assertThatThrownBy(() -> service.getVaccinations("pet", "other", 0, 4))
                    .isInstanceOf(BusinessException.class);
                assertThatThrownBy(() -> service.getVaccinations("deleted", "owner", 0, 4))
                    .isInstanceOf(BusinessException.class);
            } finally {
                mongo.getDb().drop();
            }
        }
    }
}
