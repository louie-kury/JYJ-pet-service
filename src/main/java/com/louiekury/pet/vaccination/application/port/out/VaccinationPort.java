package com.louiekury.pet.vaccination.application.port.out;

import com.louiekury.pet.vaccination.application.port.out.dto.VaccineName;
import com.louiekury.pet.vaccination.application.port.out.dto.Result;
import java.util.Optional;

public interface VaccinationPort {

    @lombok.Getter
    @lombok.EqualsAndHashCode
    @lombok.ToString
    class SavedRequest {
        private final Result result;
        private final String vaccineNameId;
        public SavedRequest(Result result, String vaccineNameId) {
            this.result = result;
            this.vaccineNameId = vaccineNameId;
        }
        public Result result() {
            return result;
        }
        public String vaccineNameId() {
            return vaccineNameId;
        }
    }

    boolean isOwnedPet(String petId, String caregiverId);

    Optional<VaccineName> findVaccineName(String id);
    Optional<SavedRequest> findRequest(String petId, String caregiverId, String key);

    boolean saveIfOwned(Result vaccination, String caregiverId, String key, String requestVaccineNameId);
}
