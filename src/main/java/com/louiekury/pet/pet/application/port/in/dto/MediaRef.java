package com.louiekury.pet.pet.application.port.in.dto;

public record MediaRef(String mediaId, String fileName, String contentType, long fileSize, String fileUrl) {
}
