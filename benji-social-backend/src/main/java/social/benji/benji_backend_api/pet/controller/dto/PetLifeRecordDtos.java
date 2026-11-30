package social.benji.benji_backend_api.pet.controller.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

public final class PetLifeRecordDtos {

    private PetLifeRecordDtos() {
    }

    @JsonIgnoreProperties(ignoreUnknown = false)
    public record CreateRequest(
            @NotNull PetLifeRecordEventType eventType,
            @NotNull Instant occurredAt,
            @Size(max = 200) String title,
            @Size(max = 5000) String notes,
            Map<String, Object> metadata) {
    }

    @JsonIgnoreProperties(ignoreUnknown = false)
    public record UpdateRequest(
            Instant occurredAt,
            @Size(max = 200) String title,
            @Size(max = 5000) String notes,
            Map<String, Object> metadata) {
    }

    public record EntryResponse(
            UUID id,
            PetLifeRecordEventType eventType,
            Instant occurredAt,
            String title,
            String notes,
            Map<String, Object> metadata,
            String source,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record TimelineResponse(
            String id,
            PetLifeRecordEventType eventType,
            Instant occurredAt,
            String title,
            String notes,
            Map<String, Object> metadata,
            String source,
            UUID entryId,
            Instant createdAt,
            Instant updatedAt) {
    }
}
