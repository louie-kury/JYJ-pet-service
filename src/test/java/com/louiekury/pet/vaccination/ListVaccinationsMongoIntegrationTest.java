package com.louiekury.pet.vaccination;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.vaccination.adapter.out.persistence.ListVaccinationsAdapter;
import com.louiekury.pet.vaccination.application.service.ListVaccinationsService;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.event.CommandListener;
import com.mongodb.event.CommandSucceededEvent;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.bson.BsonDocument;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnabledIfEnvironmentVariable(named = "PET_TEST_MONGODB_URI", matches = ".+")
class ListVaccinationsMongoIntegrationTest {
    @Test
    void readsOnlyLiveVaccinationsOfOwnedLivePet() {
        AtomicReference<BsonDocument> findResult = new AtomicReference<>();
        MongoClientSettings settings = MongoClientSettings.builder()
            .applyConnectionString(new ConnectionString(System.getenv("PET_TEST_MONGODB_URI")))
            .addCommandListener(new CommandListener() {
                @Override
                public void commandSucceeded(CommandSucceededEvent event) {
                    if (event.getCommandName().equals("aggregate")) {
                        findResult.set(event.getResponse());
                    }
                }
            })
            .build();
        try (MongoClient client = MongoClients.create(settings)) {
            String databaseName = "vaccination_list_test_" + UUID.randomUUID().toString().replace("-", "");
            MongoTemplate mongo = new MongoTemplate(client, databaseName);
            try {
                Document live = new Document("vaccinationId", "v1")
                    .append("vaccineNameId", "name1")
                    .append("vaccineName", "광견병")
                    .append("vaccinatedOn", "2024-01-01")
                    .append("nextVaccinationOn", "2025-01-01")
                    .append("memo", "상세 메모")
                    .append("hospitalName", "동물병원");
                Document deleted = new Document(live)
                    .append("vaccinationId", "v2")
                    .append("deletedAt", new Date());
                mongo.getCollection("pets").insertOne(new Document("_id", "pet")
                    .append("caregiverId", "owner")
                    .append("vaccinations", List.of(live, deleted)));
                mongo.getCollection("pets").insertOne(new Document("_id", "deleted")
                    .append("caregiverId", "owner")
                    .append("deletedAt", new Date())
                    .append("vaccinations", List.of(live)));
                mongo.getCollection("pets").insertOne(new Document("_id", "empty")
                    .append("caregiverId", "owner"));
                var service = new ListVaccinationsService(new ListVaccinationsAdapter(mongo));
                mongo.getCollection("pets").updateOne(new Document("_id", "pet"),
                    new Document("$push", new Document("vaccinations", new Document(live)
                        .append("vaccinationId", "v0"))));
                mongo.getCollection("pets").updateOne(new Document("_id", "pet"),
                    new Document("$push", new Document("vaccinations", new Document(live)
                        .append("vaccinationId", "v9")
                        .append("vaccinatedOn", "2025-01-01"))));
                var result = service.getVaccinations("pet", "owner", 0, 1);
                var returnedEntries = findResult.get().getDocument("cursor").getArray("firstBatch")
                    .get(0).asDocument().getArray("entries");
                assertThat(returnedEntries.get(0).asDocument()).doesNotContainKeys("memo", "hospitalName");
                assertThat(returnedEntries).hasSize(1);
                assertThat(result.getContent()).hasSize(1);
                assertThat(result.getContent().get(0).getVaccinationId()).isEqualTo("v9");
                assertThat(result.getTotalElements()).isEqualTo(3);
                assertThat(result.isHasNext()).isTrue();
                assertThat(result.getContent().get(0).getVaccineName()).isEqualTo("광견병");
                assertThat(result.getContent().get(0).getNextVaccinationOn()).hasToString("2025-01-01");
                var second = service.getVaccinations("pet", "owner", 1, 1);
                assertThat(second.getContent().get(0).getVaccinationId()).isEqualTo("v0");
                assertThat(second.isHasNext()).isTrue();
                var last = service.getVaccinations("pet", "owner", 2, 1);
                assertThat(last.getContent().get(0).getVaccinationId()).isEqualTo("v1");
                assertThat(last.isHasNext()).isFalse();
                assertThat(service.getVaccinations("pet", "owner", Integer.MAX_VALUE, 100).getContent()).isEmpty();
                var empty = service.getVaccinations("empty", "owner", 0, 4);
                assertThat(empty.getContent()).isEmpty();
                assertThat(empty.getTotalElements()).isZero();
                assertThat(empty.isHasNext()).isFalse();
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
