package com.louiekury.pet.pet.adapter.out.persistence;

import com.louiekury.pet.pet.application.port.in.dto.MediaRef;
import org.bson.Document;

final class MediaRefDocument {
    private MediaRefDocument() {
    }

    static Document write(MediaRef ref) {
        if (ref == null) {
            return null;
        }
        return new Document("mediaId", ref.mediaId()).append("fileName", ref.fileName())
            .append("contentType", ref.contentType()).append("fileSize", ref.fileSize())
            .append("fileUrl", ref.fileUrl());
    }

    static MediaRef read(Document pet) {
        Document ref = pet.get("profileMedia", Document.class);
        if (ref == null) {
            return null;
        }
        return new MediaRef(ref.getString("mediaId"), ref.getString("fileName"), ref.getString("contentType"),
            ref.get("fileSize", Number.class).longValue(), ref.getString("fileUrl"));
    }
}
