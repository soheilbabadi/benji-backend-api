package social.benji.benji_backend_api.pet.controller.dto;

import java.time.Instant;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

public record UpdatePetLifeRecordEntryRequest(
        PetLifeRecordEventType eventType,
        Instant occurredAt,
        @Size(max = 200) String title,
        @Size(max = 2000) String notes,
        JsonNode metadata) {
}
