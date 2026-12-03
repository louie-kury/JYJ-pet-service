package com.louiekury.pet.vaccination.adapter.in.web;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.application.port.in.UpdateVaccinationUseCase;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class UpdateVaccinationWebAdapter {

    private static final Set<String> FIELDS = Set.of(
        "vaccineNameId",
        "vaccinatedOn",
        "nextVaccinationOn",
        "doseNumber",
        "hospitalName",
        "memo"
    );

    private final UpdateVaccinationUseCase useCase;

    public Result update(String petId, String vaccinationId, String caregiverId, JsonNode body) {

        if (!body.isObject()) throw invalid();

        Map<String, Object> changes = new LinkedHashMap<>();

        body.propertyNames().forEach(field -> {
            if (!FIELDS.contains(field)) throw invalid();
            JsonNode value = body.get(field);

            if (value.isNull()) {
                changes.put(field, null);
                return;
            }

            if (field.equals("doseNumber")) {
                if (!value.isIntegralNumber() || !value.canConvertToInt()) throw invalid();
                changes.put(field, value.intValue());
            } else {
                if (!value.isString()) throw invalid();
                String text = value.stringValue();

                if (field.equals("vaccinatedOn") || field.equals("nextVaccinationOn")) {

                    if (!text.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw invalid();

                    try {
                        changes.put(field, LocalDate.parse(text));
                    } catch (DateTimeParseException e) {
                        throw invalid();
                    }
                } else changes.put(field, text);
            }
        });

        return useCase.update(petId, vaccinationId, caregiverId, changes);
    }

    private static BusinessException invalid() {
        return new BusinessException(ErrorCode.VALIDATION_ERROR);
    }
}
