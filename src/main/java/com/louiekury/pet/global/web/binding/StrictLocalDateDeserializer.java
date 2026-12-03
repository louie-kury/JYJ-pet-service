package com.louiekury.pet.global.web.binding;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class StrictLocalDateDeserializer extends ValueDeserializer<LocalDate> {
    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext context) {

        if (!parser.hasToken(JsonToken.VALUE_STRING)) {
            return context.reportInputMismatch(LocalDate.class, "날짜는 YYYY-MM-DD 문자열이어야 합니다.");
        }
        String value = parser.getString();

        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            return context.reportInputMismatch(LocalDate.class, "날짜는 YYYY-MM-DD 문자열이어야 합니다.");
        }

        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            return context.reportInputMismatch(LocalDate.class, "유효하지 않은 날짜입니다.");
        }
    }
}
