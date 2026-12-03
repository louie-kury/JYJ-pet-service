package com.louiekury.pet.vaccination;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.louiekury.pet.vaccination.adapter.in.web.UpdateVaccinationWebAdapter;
import com.louiekury.pet.vaccination.application.port.in.UpdateVaccinationUseCase;
import com.louiekury.pet.vaccination.application.port.out.UpdateVaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.VaccinationPort;
import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import com.louiekury.pet.vaccination.application.service.UpdateVaccinationService;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class UpdateVaccinationTest {
    private final UpdateVaccinationPort port = mock(UpdateVaccinationPort.class);
    private final VaccinationPort names = mock(VaccinationPort.class);
    private final UpdateVaccinationService service = new UpdateVaccinationService(port, names);
    private final JsonMapper mapper = new JsonMapper();

    @Test
    void emptyAndRequiredNullAreRejected() {
        expect(ErrorCode.EMPTY_UPDATE, () -> service.update("p", "v", "owner", Map.of()));
        Map<String, Object> changes = new HashMap<>();
        changes.put("vaccinatedOn", null);
        expect(ErrorCode.VALIDATION_ERROR, () -> service.update("p", "v", "owner", changes));
        changes.clear();
        changes.put("vaccineNameId", " ");
        expect(ErrorCode.VALIDATION_ERROR, () -> service.update("p", "v", "owner", changes));
        verifyNoInteractions(port, names);
    }

    @Test
    void changedVaccineNameIsResolvedAndMissingVaccineIsRejected() {
        when(port.exists("p", "v", "owner")).thenReturn(true);
        when(names.findVaccineName("new")).thenReturn(Optional.of(new VaccineName("canonical", "새 접종명")));
        expect(ErrorCode.NOT_FOUND, () -> service.update("p", "v", "owner", Map.of("vaccineNameId", "new")));
        verify(port).update("p", "v", "owner", Map.of("vaccineNameId", "canonical", "vaccineName", "새 접종명"));
        expect(ErrorCode.VACCINE_NAME_NOT_FOUND, () -> service.update("p", "v", "owner", Map.of("vaccineNameId", "missing")));
    }

    @Test
    void inaccessibleEntryDoesNotQueryVaccineCatalog() {
        expect(ErrorCode.NOT_FOUND, () -> service.update("p", "v", "other", Map.of("vaccineNameId", "new")));
        verifyNoInteractions(names);
        verify(port, never()).update(any(), any(), any(), any());
    }

    @Test
    void webPreservesNullAndRejectsUnknownAndInvalidTypes() {
        var useCase = mock(UpdateVaccinationUseCase.class);
        var web = new UpdateVaccinationWebAdapter(useCase);
        web.update("p", "v", "owner", mapper.readTree("{\"memo\":null}"));
        Map<String, Object> expected = new HashMap<>(); expected.put("memo", null);
        verify(useCase).update("p", "v", "owner", expected);
        expect(ErrorCode.VALIDATION_ERROR, () -> web.update("p", "v", "owner", mapper.readTree("{\"doseNumber\":1.5}")));
        expect(ErrorCode.VALIDATION_ERROR, () -> web.update("p", "v", "owner", mapper.readTree("{\"unknown\":1}")));
        expect(ErrorCode.VALIDATION_ERROR, () -> web.update("p", "v", "owner", mapper.readTree("{\"vaccinatedOn\":\"2026-02-30\"}")));
    }

    private static void expect(ErrorCode code, Runnable action) {
        assertThatThrownBy(action::run).isInstanceOf(BusinessException.class)
            .satisfies(e -> assertThat(((BusinessException) e).getErrorCode()).isEqualTo(code));
    }
}
