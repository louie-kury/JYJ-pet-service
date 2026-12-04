package com.louiekury.pet.vaccination;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import org.junit.jupiter.api.*;
import com.louiekury.pet.global.web.exception.GlobalExceptionHandler;
import com.louiekury.pet.pet.adapter.in.web.PetRegistrationAuthInterceptor;
import com.louiekury.pet.vaccination.adapter.in.web.VaccinationController;
import com.louiekury.pet.vaccination.adapter.out.persistence.VaccinationPersistenceAdapter;
import com.louiekury.pet.vaccination.application.service.CreateVaccinationService;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.bson.Document;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentMatchers;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@EnabledIfEnvironmentVariable(named = "PET_TEST_MONGODB_URI", matches = ".+")
class VaccinationIdempotencyMongoIntegrationTest {
    private MongoClient client;
    private MongoTemplate mongo;
    private MockMvc mvc;
    private static final String BODY = "{\"vaccineNameId\":\"v1\",\"vaccinatedOn\":\"2024-02-29\"}";

    @BeforeEach void setup() {
        client = MongoClients.create(System.getenv("PET_TEST_MONGODB_URI"));
        mongo = new MongoTemplate(client, "vaccination_test_" + UUID.randomUUID().toString().replace("-", ""));
        mongo.getCollection("pets").insertMany(List.of(new Document("_id", "pet-1").append("caregiverId", "owner"),
            new Document("_id", "pet-2").append("caregiverId", "owner")));
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.query(anyString(), ArgumentMatchers.<RowMapper<VaccineName>>any(), anyString()))
            .thenReturn(List.of(new VaccineName("v1", "광견병")));
        var service = new CreateVaccinationService(new VaccinationPersistenceAdapter(mongo, jdbc), Clock.systemUTC());
        mvc = MockMvcBuilders.standaloneSetup(new VaccinationController(service)).setControllerAdvice(new GlobalExceptionHandler())
            .defaultRequest(post("/").requestAttr(PetRegistrationAuthInterceptor.CAREGIVER_ID, "owner")).build();
    }

    @AfterEach void cleanup() { if (mongo != null) mongo.getDb().drop(); if (client != null) client.close(); }

    @Test void retryReturnsOriginalResponseAndChangedBodyConflicts() throws Exception {
        String first = submit("pet-1", "key-1", BODY).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String retry = submit("pet-1", "key-1", BODY).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        assertThat(retry).isEqualTo(first);
        submit("pet-1", "key-1", BODY.replace("2024-02-29", "2024-02-28"))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("IDEMPOTENCY_CONFLICT"));
        assertThat(entries("pet-1")).hasSize(1);
    }

    @Test void identicalRequestReplaysWhenStoredVaccineIdHasDifferentCase() throws Exception {
        String body = BODY.replace("v1", "V1");
        String first = submit("pet-1", "case-key", body).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        String retry = submit("pet-1", "case-key", body).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        assertThat(retry).isEqualTo(first);
        assertThat(entries("pet-1")).hasSize(1);
        submit("pet-1", "case-key", BODY).andExpect(status().isConflict());
    }

    @Test void simultaneousRequestsStoreOneAndReturnSameResponse() throws Exception {
        var executor = Executors.newFixedThreadPool(2);
        var start = new CountDownLatch(1);
        try {
            var one = executor.submit(() -> { start.await(); return submit("pet-1", "race", BODY).andReturn().getResponse(); });
            var two = executor.submit(() -> { start.await(); return submit("pet-1", "race", BODY).andReturn().getResponse(); });
            start.countDown();
            var first = one.get(20, TimeUnit.SECONDS);
            var second = two.get(20, TimeUnit.SECONDS);
            assertThat(first.getStatus()).isEqualTo(201);
            assertThat(second.getStatus()).isEqualTo(201);
            assertThat(second.getContentAsString()).isEqualTo(first.getContentAsString());
            assertThat(entries("pet-1")).hasSize(1);
        } finally { executor.shutdownNow(); }
    }

    @Test void sameKeyCanBeUsedForDifferentPet() throws Exception {
        submit("pet-1", "key-1", BODY).andExpect(status().isCreated());
        submit("pet-2", "key-1", BODY).andExpect(status().isCreated());
        assertThat(entries("pet-1")).hasSize(1);
        assertThat(entries("pet-2")).hasSize(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"vaccineNameId\":\"v2\",\"vaccinatedOn\":\"2024-02-29\"}",
        "{\"vaccineNameId\":\"v1\",\"vaccinatedOn\":\"2024-02-28\"}",
        "{\"vaccineNameId\":\"v1\",\"vaccinatedOn\":\"2024-02-29\",\"nextVaccinationOn\":\"2024-03-01\"}",
        "{\"vaccineNameId\":\"v1\",\"vaccinatedOn\":\"2024-02-29\",\"doseNumber\":1}",
        "{\"vaccineNameId\":\"v1\",\"vaccinatedOn\":\"2024-02-29\",\"hospitalName\":\"병원\"}",
        "{\"vaccineNameId\":\"v1\",\"vaccinatedOn\":\"2024-02-29\",\"memo\":\"메모\"}"
    })
    void differentBodyFieldsConflict(String changed) throws Exception {
        submit("pet-1", "key", BODY).andExpect(status().isCreated());
        submit("pet-1", "key", changed).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("IDEMPOTENCY_CONFLICT"));
        assertThat(entries("pet-1")).hasSize(1);
    }

    @Test void omittedAndNullOptionalFieldsReplaySameResponse() throws Exception {
        String first = submit("pet-1", "key", BODY).andReturn().getResponse().getContentAsString();
        String same = "{\"vaccineNameId\":\"v1\",\"vaccinatedOn\":\"2024-02-29\",\"memo\":null}";
        String second = submit("pet-1", "key", same).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        assertThat(second).isEqualTo(first);
        assertThat(entries("pet-1")).hasSize(1);
    }

    @Test void keylessRequestsRemainIndependent() throws Exception {
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/api/pets/pet-1/vaccinations").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
        }
        assertThat(entries("pet-1")).hasSize(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "한글", "!"})
    void rejectsInvalidKey(String key) throws Exception {
        submit("pet-1", key, BODY).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        assertThat(entries("pet-1")).isNull();
    }

    @Test void replayRequiresCurrentOwnershipAndActivePet() throws Exception {
        submit("pet-1", "key", BODY).andExpect(status().isCreated());
        mongo.getCollection("pets").updateOne(new Document("_id", "pet-1"),
            new Document("$set", new Document("caregiverId", "other")));
        submit("pet-1", "key", BODY).andExpect(status().isNotFound());
        assertThat(entries("pet-1")).hasSize(1);
    }

    @Test void replayUsesOriginalSnapshotAfterHistoryChanges() throws Exception {
        String first = submit("pet-1", "key", BODY).andReturn().getResponse().getContentAsString();
        mongo.getCollection("pets").updateOne(new Document("_id", "pet-1"),
            new Document("$set", new Document("vaccinations.0.memo", "변경됨")));
        String retry = submit("pet-1", "key", BODY).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        assertThat(retry).isEqualTo(first);
    }

    private ResultActions submit(String pet, String key, String body) throws Exception {
        return mvc.perform(post("/api/pets/" + pet + "/vaccinations").header("Idempotency-Key", key)
            .contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private List<?> entries(String pet) { return mongo.getCollection("pets").find(new Document("_id", pet)).first().getList("vaccinations", Document.class); }
}
