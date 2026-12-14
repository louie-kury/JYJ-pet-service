package com.louiekury.pet.pet.adapter.out.persistence;

import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PetCatalogQuery {

    private final JdbcTemplate jdbc;

    public Catalog load() {
        try {
            List<Catalog.Species> species = jdbc.query(
                "SELECT uuid, name FROM species ORDER BY id",
                (row, index) -> new Catalog.Species(row.getString("uuid"), row.getString("name")));
            List<Catalog.Breed> breeds = jdbc.query(
                "SELECT b.uuid AS id, s.uuid AS species_id, b.name AS name "
                    + "FROM breed b JOIN species s ON s.id = b.species_id ORDER BY b.name",
                (row, index) -> new Catalog.Breed(
                    row.getString("id"), row.getString("species_id"), row.getString("name")));
            if (species.stream().anyMatch(item -> blank(item.id()) || blank(item.name()))
                    || breeds.stream().anyMatch(item -> blank(item.id()) || blank(item.speciesId())
                        || blank(item.name()))) {
                throw new BusinessException(ErrorCode.REFERENCE_DATA_UNAVAILABLE);
            }
            return new Catalog(species, breeds);
        } catch (DataAccessException exception) {
            throw new BusinessException(ErrorCode.REFERENCE_DATA_UNAVAILABLE, exception);
        }
    }

    public record Catalog(List<Species> species, List<Breed> breeds) {
        public record Species(String id, String name) {}

        public record Breed(String id, String speciesId, String name) {}
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
