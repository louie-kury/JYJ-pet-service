package com.louiekury.pet.global.swagger;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "오류 응답")
@lombok.Getter
@lombok.EqualsAndHashCode
@lombok.ToString
public class ApiErrorSchema {
    private final String code;
    private final String message;

    public ApiErrorSchema(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String code() {
        return code;
    }

    public String message() {
        return message;
    }
}
