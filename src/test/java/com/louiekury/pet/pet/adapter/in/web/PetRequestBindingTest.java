package com.louiekury.pet.pet.adapter.in.web;

import com.louiekury.pet.global.config.WebBindingConfig;
import com.louiekury.pet.pet.adapter.in.web.dto.request.CreatePetRequestDto;
import com.louiekury.pet.pet.adapter.in.web.dto.request.UpdatePetRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PetRequestBindingTest {
    private final JsonMapper mapper = mapper();

    private static JsonMapper mapper() {
        var builder = JsonMapper.builder().disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        WebBindingConfig.configure(builder);
        return builder.build();
    }

    @Test
    void distinguishesOmittedNullAndValue() {
        UpdatePetRequest request = mapper.readValue("{\"weight\":null,\"name\":\"루이\",\"isNeutered\":false}", UpdatePetRequest.class);
        assertThat(request.getWeight().isPresent()).isTrue();
        assertThat(request.getWeight().getValue()).isNull();
        assertThat(request.getName().getValue()).isEqualTo("루이");
        assertThat(request.getIsNeutered().getValue()).isFalse();
        assertThat(request.getBirth().isPresent()).isFalse();
    }

    @Test
    void acceptsDateAndNullForBothRequests() {
        var date = LocalDate.of(2024, 2, 29);
        assertThat(mapper.readValue("{\"birth\":\"2024-02-29\"}", CreatePetRequestDto.class).getBirth()).isEqualTo(date);
        assertThat(mapper.readValue("{\"birth\":null}", CreatePetRequestDto.class).getBirth()).isNull();
        assertThat(mapper.readValue("{\"birth\":\"2024-02-29\"}", UpdatePetRequest.class).getBirth().getValue()).isEqualTo(date);
        var nullBirth = mapper.readValue("{\"birth\":null}", UpdatePetRequest.class).getBirth();
        assertThat(nullBirth.isPresent()).isTrue();
        assertThat(nullBirth.getValue()).isNull();
    }

    @Test
    void preservesDecimalPrecision() {
        UpdatePetRequest request = mapper.readValue("{\"weight\":200.00000000000000001}", UpdatePetRequest.class);
        assertThat(request.getWeight().getValue()).isEqualTo(new BigDecimal("200.00000000000000001"));
    }

    @Test
    void rejectsDuplicateFields() {
        assertThatThrownBy(() -> mapper.readValue("{\"name\":\"a\",\"name\":\"b\"}", UpdatePetRequest.class))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    void rejectsUnknownFields() {
        assertThatThrownBy(() -> mapper.readValue("{\"unknown\":1}", UpdatePetRequest.class))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    void rejectsInternalPresenceField() {
        assertThatThrownBy(() -> mapper.readValue("{\"namePresent\":true}", UpdatePetRequest.class))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    void rejectsWrongFieldType() {
        assertThatThrownBy(() -> mapper.readValue("{\"weight\":\"2\"}", UpdatePetRequest.class))
            .isInstanceOf(RuntimeException.class);
    }
}
