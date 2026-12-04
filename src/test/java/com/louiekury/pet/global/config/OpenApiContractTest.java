package com.louiekury.pet.global.config;

import com.louiekury.pet.global.security.AuthenticatedMember;
import com.louiekury.pet.pet.adapter.in.web.PetController;
import com.louiekury.pet.pet.adapter.in.web.PetDeleteController;
import com.louiekury.pet.pet.adapter.in.web.PetDeleteWebAdapter;
import com.louiekury.pet.pet.adapter.in.web.PetUpdateController;
import com.louiekury.pet.pet.adapter.in.web.PetWebAdapter;
import com.louiekury.pet.vaccination.adapter.in.web.VaccinationController;
import com.louiekury.pet.vaccination.adapter.in.web.DeleteVaccinationController;
import com.louiekury.pet.vaccination.adapter.in.web.DeleteVaccinationWebAdapter;
import com.louiekury.pet.vaccination.adapter.in.web.UpdateVaccinationController;
import com.louiekury.pet.vaccination.adapter.in.web.UpdateVaccinationWebAdapter;
import com.louiekury.pet.vaccination.adapter.in.web.GetVaccinationController;
import com.louiekury.pet.vaccination.adapter.in.web.GetVaccinationWebAdapter;
import com.louiekury.pet.vaccination.application.service.CreateVaccinationService;
import com.louiekury.pet.vaccine.adapter.in.web.VaccineController;
import com.louiekury.pet.vaccine.adapter.in.web.VaccineWebAdapter;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {PetController.class, PetDeleteController.class, PetUpdateController.class,
    VaccinationController.class, DeleteVaccinationController.class, GetVaccinationController.class, UpdateVaccinationController.class, VaccineController.class}, properties = "springdoc.api-docs.enabled=true")
@Import(OpenApiConfig.class)
@ImportAutoConfiguration({
    SpringDocConfiguration.class,
    SpringDocConfigProperties.class,
    SpringDocWebMvcConfiguration.class
})
class OpenApiContractTest {
    @Autowired MockMvc mvc;
    @MockitoBean AuthenticatedMember authenticatedMember;
    @MockitoBean PetWebAdapter pets;
    @MockitoBean PetDeleteWebAdapter delete;
    @MockitoBean CreateVaccinationService vaccinations;
    @MockitoBean GetVaccinationWebAdapter vaccinationDetail;
    @MockitoBean DeleteVaccinationWebAdapter vaccinationDelete;
    @MockitoBean UpdateVaccinationWebAdapter vaccinationUpdate;
    @MockitoBean VaccineWebAdapter vaccines;

    @Test
    void petUpdateSchemaUsesOnlyIsNeuteredProperty() throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.components.schemas.PetUpdateSchema.properties.isNeutered").exists())
            .andExpect(jsonPath("$.components.schemas.PetUpdateSchema.properties.neutered").doesNotExist());
    }

    @Test
    void exposesDocumentedOperationsAndAuthentication() throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.paths..parameters[?(@.name == 'caregiverId')]").isEmpty())
            .andExpect(jsonPath("$.paths['/api/pets'].get.security[0].bearerAuth").isArray())
            .andExpect(jsonPath("$.paths['/api/pets'].post.responses['201']").exists())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}'].get.responses['401']").exists())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}'].patch.security[0].bearerAuth").isArray())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}'].patch.requestBody.content['application/json'].schema['$ref']").value("#/components/schemas/PetUpdateSchema"))
            .andExpect(jsonPath("$.paths['/api/pets/{petId}'].delete.responses['204']").exists())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations/{vaccinationId}'].patch.security[0].bearerAuth").isArray())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations/{vaccinationId}'].patch.requestBody.content['application/json'].schema['$ref']").value("#/components/schemas/UpdateVaccinationRequestSchema"))
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations'].post.responses['409']").exists())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations'].post.security[0].bearerAuth").isArray())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations'].post.requestBody.content['application/json'].schema['$ref']").value("#/components/schemas/VaccinationRequestSchema"))
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations/{vaccinationId}'].get.security[0].bearerAuth").isArray())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations/{vaccinationId}'].get.responses['404']").exists())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations/{vaccinationId}'].delete.security[0].bearerAuth").isArray())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations/{vaccinationId}'].delete.responses['204']").exists())
            .andExpect(jsonPath("$.paths['/api/vaccine-names'].get.security").doesNotExist())
            .andExpect(jsonPath("$.paths['/api/vaccine-names'].post.responses['201']").exists())
            .andExpect(jsonPath("$.components.schemas.VaccinationRequestSchema.properties.vaccinatedOn").exists())
            .andExpect(jsonPath("$.components.schemas.VaccinationRequestSchema.properties.memo.type").isArray())
            .andExpect(jsonPath("$.components.schemas.VaccinationRequestSchema.properties.memo.type[1]").value("null"))
            .andExpect(jsonPath("$.components.schemas.PetUpdateSchema.properties.name.type").value("string"));
    }
    @Test
    void vaccinationDetailResponseAllowsExplicitNulls() throws Exception {
        String json = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        String responseRef = JsonPath.read(json, "$.paths['/api/pets/{petId}/vaccinations/{vaccinationId}'].get.responses['200'].content['*/*'].schema['$ref']");
        String patchRef = JsonPath.read(json, "$.paths['/api/pets/{petId}/vaccinations/{vaccinationId}'].patch.responses['200'].content['*/*'].schema['$ref']");
        assertThat(patchRef).isEqualTo(responseRef);
        String responseName = responseRef.substring(responseRef.lastIndexOf('/') + 1);
        String detailRef = JsonPath.read(json, "$.components.schemas." + responseName + ".properties.data['$ref']");
        String detailName = detailRef.substring(detailRef.lastIndexOf('/') + 1);
        for (String field : List.of("nextVaccinationOn", "doseNumber", "hospitalName", "memo")) {
            Object types = JsonPath.read(json, "$.components.schemas." + detailName + ".properties." + field + ".type");
            assertThat(types).as(field).isInstanceOf(List.class);
            assertThat(((List<?>) types).contains("null")).as(field).isTrue();
        }
    }

    @ParameterizedTest
    @CsvSource({
        "CreatePetRequestDto,breedId", "CreatePetRequestDto,profileMediaId", "CreatePetRequestDto,birth",
        "CreatePetRequestDto,isNeutered", "CreatePetRequestDto,weight", "CreatePetRequestDto,basicVaccinationCompleted",
        "PetUpdateSchema,breedId", "PetUpdateSchema,profileMediaId", "PetUpdateSchema,birth",
        "PetUpdateSchema,isNeutered", "PetUpdateSchema,weight", "PetUpdateSchema,basicVaccinationCompleted"
    })
    void optionalPetFieldsAcceptExplicitNull(String schema, String field) throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.components.schemas." + schema + ".properties." + field + ".type",
                Matchers.hasItem("null")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"CreatePetRequestDto", "PetUpdateSchema"})
    void sexEnumeratesSupportedValues(String schema) throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(jsonPath("$.components.schemas." + schema + ".properties.sex.enum",
                Matchers.containsInAnyOrder("MALE", "FEMALE")))
            .andExpect(jsonPath("$.components.schemas." + schema + ".properties.sex.type").value("string"));
    }

    @Test
    void petDetailDocumentsQueryFailure() throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(jsonPath("$.paths['/api/pets/{petId}'].get.responses['503'].description",
                Matchers.containsString("조회")));
    }
    @ParameterizedTest
    @CsvSource({
        "CreatePetRequestDto,name", "CreatePetRequestDto,speciesId", "CreatePetRequestDto,sex",
        "PetUpdateSchema,name", "PetUpdateSchema,speciesId", "PetUpdateSchema,sex"
    })
    void requiredPetValuesDoNotAcceptNull(String schema, String field) throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(jsonPath("$.components.schemas." + schema + ".properties." + field + ".type").value("string"));
    }
}
