package com.louiekury.pet.global.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AuthenticatedMemberTest {
    private static final String KEY = "a".repeat(32);
    private static final String ACCOUNT = "owner-1";

    private JWTClaimsSet.Builder claims() {
        Instant now = Instant.now();
        return new JWTClaimsSet.Builder().issuer("gateway").audience(List.of("pet-service"))
                .subject(ACCOUNT).claim("accountId", ACCOUNT).jwtID("id-1")
                .issueTime(Date.from(now)).expirationTime(Date.from(now.plusSeconds(60)));
    }

    private String token(String key, JWSAlgorithm alg, Consumer<JWTClaimsSet.Builder> change) throws Exception {
        var builder = claims();
        change.accept(builder);
        var built = builder.build();
        var json = built.toJSONObject();
        json.put("aud", built.getAudience());
        var jwt = new JWSObject(new JWSHeader(alg), new Payload(json));
        jwt.sign(new MACSigner(key.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }

    private void rejects(String token) {
        assertThatThrownBy(() -> new AuthenticatedMember(KEY).require(ACCOUNT, token))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.UNAUTHORIZED));
    }

    @ParameterizedTest
    @ValueSource(ints = {32, 47, 48, 63, 64, 80})
    void acceptsGatewayKeyLengthAndAlgorithm(int length) throws Exception {
        String key = "a".repeat(length);
        var alg = length >= 64 ? JWSAlgorithm.HS512 : length >= 48 ? JWSAlgorithm.HS384 : JWSAlgorithm.HS256;
        assertThat(new AuthenticatedMember(key).require(ACCOUNT, token(key, alg, b -> {}))).isEqualTo(ACCOUNT);
    }

    @Test void rejectsMissingIdentity() { rejects(null); }
    @Test void rejectsMalformed() { rejects("invalid"); }
    @Test void rejectsWrongSignature() throws Exception { rejects(token("b".repeat(32), JWSAlgorithm.HS256, b -> {})); }
    @Test void rejectsWrongAlgorithm() throws Exception { rejects(token("a".repeat(64), JWSAlgorithm.HS512, b -> {})); }
    @Test void rejectsIssuer() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.issuer("other"))); }
    @Test void rejectsAudience() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.audience(List.of("media-service")))); }
    @Test void rejectsMultipleAudiences() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.audience(List.of("pet-service", "media-service")))); }
    @Test void rejectsSubjectMismatch() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.subject("other"))); }
    @Test void rejectsAccountMismatch() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.claim("accountId", "other"))); }
    @Test void rejectsMissingId() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.jwtID(null))); }
    @Test void rejectsMissingIssuedAt() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.issueTime(null))); }
    @Test void rejectsMissingExpiry() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.expirationTime(null))); }
    @Test void rejectsExpired() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.issueTime(Date.from(Instant.now().minusSeconds(100))).expirationTime(Date.from(Instant.now().minusSeconds(40))))); }
    @Test void rejectsFutureIssuedAt() throws Exception { rejects(token(KEY, JWSAlgorithm.HS256, b -> b.issueTime(Date.from(Instant.now().plusSeconds(60))).expirationTime(Date.from(Instant.now().plusSeconds(120))))); }
    @Test void rejectsExcessiveLifetime() throws Exception {
        Instant issuedAt = Instant.now();
        rejects(token(KEY, JWSAlgorithm.HS256, b -> b.issueTime(Date.from(issuedAt))
                .expirationTime(Date.from(issuedAt.plusSeconds(301)))));
    }
    @Test void acceptsMaximumLifetime() throws Exception {
        Instant issuedAt = Instant.now();
        assertThat(new AuthenticatedMember(KEY).require(ACCOUNT, token(KEY, JWSAlgorithm.HS256,
                b -> b.issueTime(Date.from(issuedAt))
                        .expirationTime(Date.from(issuedAt.plusSeconds(300)))))).isEqualTo(ACCOUNT);
    }
    @ParameterizedTest
    @ValueSource(strings = {"INTERNAL_JWT_SECRET", "PET_AUTH_INTERNAL_TOKEN_SECRET", "pet.auth.internal-token-secret"})
    void readsInternalKeyFromApplicationYaml(String property) throws Exception {
        assertConfiguredKey(property + "=" + KEY);
    }
    @Test void prefersStandardKeyOverLegacyKey() throws Exception {
        assertConfiguredKey("INTERNAL_JWT_SECRET=" + KEY, "PET_AUTH_INTERNAL_TOKEN_SECRET=obsolete");
    }

    private void assertConfiguredKey(String... properties) throws Exception {
        String signed = token(KEY, JWSAlgorithm.HS256, b -> {});
        new ApplicationContextRunner()
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withBean(AuthenticatedMember.class)
                .withPropertyValues(properties)
                .run(context -> assertThat(context.getBean(AuthenticatedMember.class).require(ACCOUNT, signed)).isEqualTo(ACCOUNT));
    }
    @Test void rejectsMissingConfiguration() {
        assertThatThrownBy(() -> new AuthenticatedMember("short").require(ACCOUNT, "token"))
                .isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.AUTH_SERVICE_UNAVAILABLE));
    }
}
