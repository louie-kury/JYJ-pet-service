package com.louiekury.pet.pet.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.louiekury.pet.global.security.AuthenticatedMember;
import com.louiekury.pet.shared.exception.BusinessException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class GatewayIdentityInterceptorTest {
    private static final String KEY = "a".repeat(32);
    private final PetRegistrationAuthInterceptor interceptor =
            new PetRegistrationAuthInterceptor(new AuthenticatedMember(KEY));

    private String token() throws Exception {
        long now = Instant.now().getEpochSecond();
        var jwt = new JWSObject(new JWSHeader(JWSAlgorithm.HS256), new Payload(Map.of(
                "iss", "gateway", "aud", List.of("pet-service"), "sub", "owner",
                "accountId", "owner", "jti", "id", "iat", now, "exp", now + 60)));
        jwt.sign(new MACSigner(KEY.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }

    private MockHttpServletRequest request() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/pets");
        request.addHeader("X-Account-Id", "owner");
        request.addHeader("X-Internal-Token", token());
        return request;
    }

    @Test void propagatesVerifiedOwner() throws Exception {
        var request = request();
        assertThat(interceptor.preHandle(request, new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(request.getAttribute(PetRegistrationAuthInterceptor.CAREGIVER_ID)).isEqualTo("owner");
    }

    @Test void rejectsDuplicateAccountHeader() throws Exception {
        var request = request();
        request.addHeader("X-Account-Id", "owner");
        assertThatThrownBy(() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()))
                .isInstanceOf(BusinessException.class);
    }

    @Test void rejectsDuplicateTokenHeader() throws Exception {
        var request = request();
        request.addHeader("X-Internal-Token", token());
        assertThatThrownBy(() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()))
                .isInstanceOf(BusinessException.class);
    }

    @Test void rejectsDirectBearerOnly() {
        var request = new MockHttpServletRequest("GET", "/api/pets");
        request.addHeader("Authorization", "Bearer access-token");
        assertThatThrownBy(() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()))
                .isInstanceOf(BusinessException.class);
    }
}
