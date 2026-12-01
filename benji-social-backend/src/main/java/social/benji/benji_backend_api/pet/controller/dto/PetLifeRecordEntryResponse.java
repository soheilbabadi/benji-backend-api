package social.benji.benji_backend_api.pet.controller.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import social.benji.benji_backend_api.pet.domain.PetLifeRecordEntry;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordSource;

public record PetLifeRecordEntryResponse(
        UUID id,
        UUID petId,
        PetLifeRecordEventType eventType,
        Instant occurredAt,
        String title,
        String notes,
        JsonNode metadata,
        PetLifeRecordSource source,
        UUID actorUserId,
        Instant createdAt,
        Instant updatedAt) {

    public static PetLifeRecordEntryResponse from(PetLifeRecordEntry entry, JsonNode metadata) {
        return new PetLifeRecordEntryResponse(
                entry.getId(), entry.getPetId(), entry.getEventType(), entry.getOccurredAt(),
                entry.getTitle(), entry.getNotes(), metadata, entry.getSource(),
                entry.getActorUserId(), entry.getCreatedAt(), entry.getUpdatedAt());
    }
}
