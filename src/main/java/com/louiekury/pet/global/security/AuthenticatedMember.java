package com.louiekury.pet.global.security;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.json.JsonMapper;

@Component
public class AuthenticatedMember {

    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
    private final byte[] key;
    private final JWSAlgorithm algorithm;

    public AuthenticatedMember(@Value("${PET_AUTH_INTERNAL_TOKEN_SECRET:${pet.auth.internal-token-secret:}}") String secret) {
        this.key = secret.getBytes(StandardCharsets.UTF_8);
        this.algorithm = key.length >= 64 ? JWSAlgorithm.HS512
                : key.length >= 48 ? JWSAlgorithm.HS384 : JWSAlgorithm.HS256;
    }

    public String require(String accountId, String token) {

        if (accountId == null || accountId.isBlank() || token == null || token.isBlank()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        if (key.length < 32) throw new BusinessException(ErrorCode.AUTH_SERVICE_UNAVAILABLE);
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            var header = JSON.readTree(jwt.getHeader().getParsedBase64URL().decode());

            if (!header.path("alg").isString() || header.has("zip")
                    || !algorithm.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(key))) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }

            var payload = JSON.readTree(jwt.getPayload().toBytes());
            var sub = payload.path("sub");
            var account = payload.path("accountId");
            var jti = payload.path("jti");
            var aud = payload.path("aud");
            var iat = payload.path("iat");
            var exp = payload.path("exp");

            if (!payload.path("iss").isString() || !"gateway".equals(payload.path("iss").asString())
                    || !aud.isArray() || aud.size() != 1 || !aud.get(0).isString()
                    || !"pet-service".equals(aud.get(0).asString())
                    || !sub.isString() || sub.asString().isBlank() || !account.isString()
                    || !jti.isString() || jti.asString().isBlank()
                    || !accountId.equals(sub.asString()) || !accountId.equals(account.asString())
                    || !iat.isIntegralNumber() || !exp.isIntegralNumber()
                    || !iat.canConvertToLong() || !exp.canConvertToLong()) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }

            long issued = iat.longValue();
            long expires = exp.longValue();
            long now = Instant.now().getEpochSecond();

            if (issued > now + 30 || expires <= now - 30 || issued >= expires
                    || issued < expires - 300 || expires < 0 || issued < 0) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }

            return accountId;
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
    }
}
