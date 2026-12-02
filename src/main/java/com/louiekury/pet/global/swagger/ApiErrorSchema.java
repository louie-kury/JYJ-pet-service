package com.louiekury.pet.global.swagger;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "오류 응답")
public record ApiErrorSchema(String code, String message) { }
