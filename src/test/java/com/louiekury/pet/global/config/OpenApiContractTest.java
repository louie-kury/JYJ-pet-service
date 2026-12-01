package com.louiekury.pet.global.config;

import com.louiekury.pet.pet.adapter.in.web.PetController;
import com.louiekury.pet.pet.adapter.in.web.PetDeleteController;
import com.louiekury.pet.pet.adapter.in.web.PetDeleteWebAdapter;
import com.louiekury.pet.pet.adapter.in.web.PetUpdateController;
import com.louiekury.pet.pet.adapter.in.web.PetWebAdapter;
import com.louiekury.pet.vaccination.adapter.in.web.VaccinationController;
import com.louiekury.pet.vaccination.application.CreateVaccinationService;
import com.louiekury.pet.vaccine.adapter.in.web.VaccineController;
import com.louiekury.pet.vaccine.adapter.in.web.VaccineWebAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {PetController.class, PetDeleteController.class, PetUpdateController.class,
    VaccinationController.class, VaccineController.class}, properties = "springdoc.api-docs.enabled=true")
@Import(OpenApiConfig.class)
@org.springframework.boot.autoconfigure.ImportAutoConfiguration({
    org.springdoc.core.configuration.SpringDocConfiguration.class,
    org.springdoc.core.properties.SpringDocConfigProperties.class,
    org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration.class
})
class OpenApiContractTest {
    @Autowired MockMvc mvc;
    @MockitoBean com.louiekury.pet.global.security.AuthenticatedMember authenticatedMember;
    @MockitoBean PetWebAdapter pets;
    @MockitoBean PetDeleteWebAdapter delete;
    @MockitoBean CreateVaccinationService vaccinations;
    @MockitoBean VaccineWebAdapter vaccines;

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
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations'].post.responses['409']").exists())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations'].post.security[0].bearerAuth").isArray())
            .andExpect(jsonPath("$.paths['/api/pets/{petId}/vaccinations'].post.requestBody.content['application/json'].schema['$ref']").value("#/components/schemas/VaccinationRequestSchema"))
            .andExpect(jsonPath("$.paths['/api/vaccine-names'].get.security").doesNotExist())
            .andExpect(jsonPath("$.paths['/api/vaccine-names'].post.responses['201']").exists())
            .andExpect(jsonPath("$.components.schemas.VaccinationRequestSchema.properties.vaccinatedOn").exists())
            .andExpect(jsonPath("$.components.schemas.VaccinationRequestSchema.properties.memo.type").isArray())
            .andExpect(jsonPath("$.components.schemas.VaccinationRequestSchema.properties.memo.type[1]").value("null"))
            .andExpect(jsonPath("$.components.schemas.PetUpdateSchema.properties.name.type").value("string"));
    }
}
