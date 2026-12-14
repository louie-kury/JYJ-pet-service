package com.louiekury.pet.global.security;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PetMediaTokens {
    private static final String PET = "pet-service";
    private static final String MEDIA = "media-service";
    private static final JsonMapper JSON = JsonMapper.builder()
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();

    private final byte[] key;
    private final JWSAlgorithm algorithm;
    private final Clock clock;

    public PetMediaTokens(@Value("${PET_MEDIA_JWT_SECRET:}") String secret, Clock clock) {
        this.key = secret.getBytes(StandardCharsets.UTF_8);
        this.algorithm = key.length >= 64 ? JWSAlgorithm.HS512
            : key.length >= 48 ? JWSAlgorithm.HS384 : JWSAlgorithm.HS256;
        this.clock = clock;
    }

    public String issue() {
        requireConfigured();
        Instant now = clock.instant();
        Map<String, Object> claims = Map.of("iss", PET, "sub", PET, "aud", List.of(MEDIA),
            "scope", "pet-profile-photos:manage", "iat", now.getEpochSecond(),
            "exp", now.plusSeconds(60).getEpochSecond(), "jti", UUID.randomUUID().toString());
        JWSObject token = new JWSObject(new JWSHeader(algorithm), new Payload(claims));
        try {
            token.sign(new MACSigner(key));
            return token.serialize();
        } catch (JOSEException exception) {
            throw new BusinessException(ErrorCode.AUTH_SERVICE_UNAVAILABLE, exception);
        }
    }

    public void requireMedia(String serialized) {
        if (serialized == null || serialized.isBlank() || serialized.length() > 4096) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        requireConfigured();
        try {
            SignedJWT jwt = SignedJWT.parse(serialized);
            JsonNode header = JSON.readTree(jwt.getHeader().getParsedBase64URL().decode());
            if (!header.path("alg").isString() || header.has("zip")
                || !algorithm.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(key))) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }
            JsonNode claims = JSON.readTree(jwt.getPayload().toBytes());
            JsonNode aud = claims.path("aud");
            long now = clock.instant().getEpochSecond();
            long issued = claims.path("iat").longValue();
            long expires = claims.path("exp").longValue();
            String tokenId = claims.path("jti").asString();
            if (!claims.path("iat").isIntegralNumber() || !claims.path("iat").canConvertToLong()
                || !claims.path("exp").isIntegralNumber() || !claims.path("exp").canConvertToLong()
                || issued < 0 || issued > now + 5 || expires <= now || expires <= issued
                || expires - issued > 60 || !claims.path("jti").isString()
                || !UUID.fromString(tokenId).toString().equals(tokenId)) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }
            if (!MEDIA.equals(claims.path("iss").asString()) || !MEDIA.equals(claims.path("sub").asString())
                || !aud.isArray() || aud.size() != 1 || !PET.equals(aud.get(0).asString())
                || !"pet-profile-photos:read".equals(claims.path("scope").asString())) {
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
        } catch (ParseException | JOSEException | IllegalArgumentException | tools.jackson.core.JacksonException e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, e);
        }
    }

    private void requireConfigured() {
        if (key.length < 32) {
            throw new BusinessException(ErrorCode.AUTH_SERVICE_UNAVAILABLE);
        }
    }
}
