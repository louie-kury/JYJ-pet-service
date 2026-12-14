package com.louiekury.pet.pet.adapter.out.persistence;

import com.louiekury.pet.pet.application.port.out.FindCurrentPetPhotoPort;
import com.louiekury.pet.shared.exception.BusinessException;
import com.louiekury.pet.shared.exception.ErrorCode;
import com.mongodb.MongoException;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

@Component
public class CurrentPetPhotoPersistenceAdapter implements FindCurrentPetPhotoPort {
    private final MongoTemplate mongo;

    public CurrentPetPhotoPersistenceAdapter(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public boolean exists(String petId, String caregiverId, String mediaId) {
        Criteria criteria = Criteria.where("_id").is(petId)
            .and("caregiverId").is(caregiverId)
            .and("deletedAt").is(null)
            .and("profileMediaId").is(mediaId)
            .and("profileMedia.mediaId").is(mediaId);
        try {
            return mongo.exists(Query.query(criteria), PetMongoDocument.class);
        } catch (DataAccessException | MongoException exception) {
            throw new BusinessException(ErrorCode.PET_QUERY_UNAVAILABLE, exception);
        }
    }
}
