package com.louiekury.pet.pet.adapter.out.media;

import com.louiekury.pet.global.security.PetMediaTokens;
import com.louiekury.pet.pet.application.port.in.dto.MediaRef;
import com.louiekury.pet.pet.application.port.out.AttachPetPhotoPort;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class MediaPetPhotoAdapter implements AttachPetPhotoPort {
    private static final Duration TIMEOUT = Duration.ofSeconds(2);
    private static final JsonMapper JSON = new JsonMapper();

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final String baseUrl;
    private final PetMediaTokens tokens;

    public MediaPetPhotoAdapter(@Value("${PET_MEDIA_BASE_URL:http://media-service:8082}") String baseUrl,
            PetMediaTokens tokens) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.tokens = tokens;
    }

    @Override
    public MediaRef attach(String petId, String mediaId, String caregiverId) {
        URI uri = URI.create(baseUrl + "/api/internal/pets/" + petId + "/photos/" + mediaId);
        try {
            HttpResponse<String> put = send(uri, caregiverId, "PUT");
            if (put.statusCode() < 500) {
                return read(put, mediaId);
            }
        } catch (IOException exception) {
            // Media may have committed before the response was lost.
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE, exception);
        }
        try {
            HttpResponse<String> lookup = send(uri, caregiverId, "GET");
            if (lookup.statusCode() == 404) {
                throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE);
            }
            return read(lookup, mediaId);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE, exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE, exception);
        }
    }

    private HttpResponse<String> send(URI uri, String caregiverId, String method)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(TIMEOUT)
            .header("X-Account-Id", caregiverId).header("X-Internal-Token", tokens.issue())
            .method(method, HttpRequest.BodyPublishers.noBody()).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static MediaRef read(HttpResponse<String> response, String mediaId) {
        int status = response.statusCode();
        if (status == 401 || status == 403) {
            throw new BusinessException(ErrorCode.AUTH_SERVICE_UNAVAILABLE);
        }
        if (status == 400 || status == 404 || status == 409 || status == 422) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }
        if (status != 200) {
            throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE);
        }
        try {
            JsonNode ref = JSON.readTree(response.body()).path("data");
            String fileUrl = ref.path("fileUrl").asString();
            String fileName = ref.path("fileName").asString();
            String contentType = ref.path("contentType").asString();
            long fileSize = ref.path("fileSize").longValue();
            if (!mediaId.equals(ref.path("mediaId").asString())
                || !("/media-service/api/media/" + mediaId + "/file").equals(fileUrl)
                || fileName.isBlank() || contentType.isBlank() || fileSize < 1
                || !ref.path("fileSize").isIntegralNumber() || !ref.path("fileSize").canConvertToLong()) {
                throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE);
            }
            return new MediaRef(mediaId, fileName, contentType, fileSize, fileUrl);
        } catch (tools.jackson.core.JacksonException exception) {
            throw new BusinessException(ErrorCode.MEDIA_SERVICE_UNAVAILABLE, exception);
        }
    }
}
