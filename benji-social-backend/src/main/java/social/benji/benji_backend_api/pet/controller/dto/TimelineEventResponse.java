package social.benji.benji_backend_api.pet.controller.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordSource;

public record TimelineEventResponse(
        String origin,
        String stableKey,
        UUID entryId,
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
}
