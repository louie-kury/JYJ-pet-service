package com.louiekury.pet.vaccination.application.service;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import com.louiekury.pet.vaccination.application.port.out.VaccinationPort;
import com.louiekury.pet.vaccination.domain.model.Vaccination;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateVaccinationService {

    private final VaccinationPort port;
    private final Clock clock;

    @lombok.Getter
    @lombok.EqualsAndHashCode
    @lombok.ToString
    public static class Request {
        private final String vaccineNameId;
        private final LocalDate vaccinatedOn;
        private final LocalDate nextVaccinationOn;
        private final Integer doseNumber;
        private final String hospitalName;
        private final String memo;

        public Request(
            String vaccineNameId,
            LocalDate vaccinatedOn,
            LocalDate nextVaccinationOn,
            Integer doseNumber,
            String hospitalName,
            String memo
        ) {
            this.vaccineNameId = vaccineNameId;
            this.vaccinatedOn = vaccinatedOn;
            this.nextVaccinationOn = nextVaccinationOn;
            this.doseNumber = doseNumber;
            this.hospitalName = hospitalName;
            this.memo = memo;
        }
        public String vaccineNameId() {
            return vaccineNameId;
        }
        public LocalDate vaccinatedOn() {
            return vaccinatedOn;
        }
        public LocalDate nextVaccinationOn() {
            return nextVaccinationOn;
        }
        public Integer doseNumber() {
            return doseNumber;
        }
        public String hospitalName() {
            return hospitalName;
        }
        public String memo() {
            return memo;
        }
    }

    public Result create(String petId, String caregiverId, Request request, String key) {
        if (caregiverId == null || caregiverId.isBlank()) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        if (request == null || request.vaccineNameId() == null || request.vaccineNameId().isBlank()
                || request.vaccinatedOn() == null) throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        if (key != null && !key.matches("[A-Za-z0-9_.:-]{1,128}")) throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        if (!port.isOwnedPet(petId, caregiverId)) throw new BusinessException(ErrorCode.NOT_FOUND);
        if (key != null) {
            var previous = port.findRequest(petId, caregiverId, key);
            if (previous.isPresent()) return replay(previous.get(), request);
        }

        VaccineName name = port.findVaccineName(request.vaccineNameId())
            .orElseThrow(() -> new BusinessException(ErrorCode.VACCINE_NAME_NOT_FOUND));

        Instant now = clock.instant().truncatedTo(ChronoUnit.MILLIS);

        Vaccination vaccination = Vaccination.create(petId, name.vaccineNameId(), name.name(), request.vaccinatedOn(),
            request.nextVaccinationOn(), request.doseNumber(), request.hospitalName(), request.memo());

        Result result = new Result(vaccination.vaccinationId(), vaccination.petId(),
            new VaccineName(vaccination.vaccineNameId(), vaccination.vaccineName()), vaccination.vaccinatedOn(),
            vaccination.nextVaccinationOn(), vaccination.doseNumber(), vaccination.hospitalName(), vaccination.memo(),
            now, now);

        if (!port.saveIfOwned(result, caregiverId, key, request.vaccineNameId())) {
            if (key != null) {
                var previous = port.findRequest(petId, caregiverId, key);
                if (previous.isPresent()) return replay(previous.get(), request);
            }
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return result;
    }
    private static Result replay(VaccinationPort.SavedRequest saved, Request request) {

        Result result = saved.result();

        if (!Objects.equals(saved.vaccineNameId(), request.vaccineNameId())
                || !Objects.equals(result.vaccinatedOn(), request.vaccinatedOn())
                || !Objects.equals(result.nextVaccinationOn(), request.nextVaccinationOn())
                || !Objects.equals(result.doseNumber(), request.doseNumber())
                || !Objects.equals(result.hospitalName(), request.hospitalName())
                || !Objects.equals(result.memo(), request.memo())) {
            throw new BusinessException(ErrorCode.IDEMPOTENCY_CONFLICT);
        }
        return result;
    }
}
