package com.louiekury.pet.pet.adapter.in.web;

import com.louiekury.pet.global.security.AuthenticatedMember;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class PetRegistrationAuthInterceptor implements HandlerInterceptor {

    public static final String CAREGIVER_ID = "pet.registration.caregiverId";
    private final AuthenticatedMember authenticatedMember;

    private static String singleHeader(HttpServletRequest request, String name) {
        var values = request.getHeaders(name);
        if (values == null || !values.hasMoreElements()) return null;
        String value = values.nextElement();
        return values.hasMoreElements() || value.indexOf(',') >= 0 ? null : value;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        if ("POST".equals(request.getMethod()) || "GET".equals(request.getMethod())
                || "HEAD".equals(request.getMethod()) || "PATCH".equals(request.getMethod())
                || "DELETE".equals(request.getMethod())) {

            request.setAttribute(
                CAREGIVER_ID,
                authenticatedMember.require(singleHeader(request, "X-Account-Id"), singleHeader(request, "X-Internal-Token"))
            );
        }

        return true;
    }
}
