package social.benji.benji_backend_api.pet.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import social.benji.benji_backend_api.pet.controller.dto.CreatePetLifeRecordEntryRequest;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordEntryResponse;
import social.benji.benji_backend_api.pet.controller.dto.TimelineEventResponse;
import social.benji.benji_backend_api.pet.controller.dto.UpdatePetLifeRecordEntryRequest;
import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.domain.PetLifeRecordEntry;
import social.benji.benji_backend_api.pet.domain.exception.PetErrors;
import social.benji.benji_backend_api.pet.repository.PetLifeRecordEntryRepository;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordSource;

@Service
public class PetLifeRecordService {

    private final PetLifeRecordEntryRepository repository;
    private final PetService petService;
    private final ObjectMapper objectMapper;

    public PetLifeRecordService(PetLifeRecordEntryRepository repository,
                                PetService petService,
                                ObjectMapper objectMapper) {
        this.repository = repository;
        this.petService = petService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PetLifeRecordEntryResponse create(UUID petId, UUID ownerId,
                                             CreatePetLifeRecordEntryRequest request) {
        petService.requireOwnedPet(petId, ownerId);
        JsonNode metadata = validateMetadata(request.metadata());
        validateWeight(request.eventType(), metadata);

        PetLifeRecordEntry entry = PetLifeRecordEntry.builder()
                .petId(petId)
                .eventType(request.eventType())
                .occurredAt(request.occurredAt())
                .title(blankToNull(request.title()))
                .notes(blankToNull(request.notes()))
                .metadata(objectMapper.valueToTree(metadata).toString())
                .source(PetLifeRecordSource.OWNER)
                .actorUserId(ownerId)
                .build();
        PetLifeRecordEntry saved = repository.save(entry);
        return PetLifeRecordEntryResponse.from(saved, metadata);
    }

    @Transactional(readOnly = true)
    public Page<PetLifeRecordEntryResponse> list(UUID petId, UUID ownerId,
                                                  PetLifeRecordEventType eventType,
                                                  Instant from, Instant to,
                                                  Pageable pageable) {
        petService.requireOwnedPet(petId, ownerId);
        validateRange(from, to);
        Pageable stable = stablePageable(pageable);

        Page<PetLifeRecordEntry> entries;
        if (eventType != null && from != null && to != null) {
            entries = repository.findByPetIdAndEventTypeAndOccurredAtBetween(
                    petId, eventType, from, to, stable);
        } else if (eventType != null) {
            entries = repository.findByPetIdAndEventType(petId, eventType, stable);
        } else if (from != null && to != null) {
            entries = repository.findByPetIdAndOccurredAtBetween(petId, from, to, stable);
        } else {
            entries = repository.findByPetId(petId, stable);
        }
        return entries.map(entry -> PetLifeRecordEntryResponse.from(entry, parseMetadata(entry)));
    }

    @Transactional
    public PetLifeRecordEntryResponse update(UUID petId, UUID entryId, UUID ownerId,
                                             UpdatePetLifeRecordEntryRequest request) {
        petService.requireOwnedPet(petId, ownerId);
        PetLifeRecordEntry entry = repository.findByIdAndPetId(entryId, petId)
                .orElseThrow(PetErrors::lifeRecordEntryNotFound);

        PetLifeRecordEventType eventType = request.eventType() == null
                ? entry.getEventType() : request.eventType();
        JsonNode metadata = request.metadata() == null
                ? parseMetadata(entry) : validateMetadata(request.metadata());
        validateWeight(eventType, metadata);

        if (request.eventType() != null) {
            entry.setEventType(request.eventType());
        }
        if (request.occurredAt() != null) {
            entry.setOccurredAt(request.occurredAt());
        }
        if (request.title() != null) {
            entry.setTitle(blankToNull(request.title()));
        }
        if (request.notes() != null) {
            entry.setNotes(blankToNull(request.notes()));
        }
        if (request.metadata() != null) {
            entry.setMetadata(metadata.toString());
        }
        PetLifeRecordEntry saved = repository.save(entry);
        return PetLifeRecordEntryResponse.from(saved, metadata);
    }

    @Transactional
    public void delete(UUID petId, UUID entryId, UUID ownerId) {
        petService.requireOwnedPet(petId, ownerId);
        PetLifeRecordEntry entry = repository.findByIdAndPetId(entryId, petId)
                .orElseThrow(PetErrors::lifeRecordEntryNotFound);
        repository.delete(entry);
    }

    @Transactional(readOnly = true)
    public Page<TimelineEventResponse> timeline(UUID petId, UUID ownerId,
                                                PetLifeRecordEventType eventType,
                                                Instant from, Instant to,
                                                Pageable pageable) {
        Pet pet = petService.requireOwnedPet(petId, ownerId);
        validateRange(from, to);

        List<PetLifeRecordEntry> persisted;
        if (eventType != null && from != null && to != null) {
            persisted = repository.findByPetIdAndEventTypeAndOccurredAtBetween(
                    petId, eventType, from, to);
        } else if (eventType != null) {
            persisted = repository.findByPetIdAndEventType(petId, eventType);
        } else if (from != null && to != null) {
            persisted = repository.findByPetIdAndOccurredAtBetween(petId, from, to);
        } else {
            persisted = repository.findByPetId(petId);
        }

        List<TimelineEventResponse> events = new ArrayList<>(persisted.size() + 8);
        for (PetLifeRecordEntry entry : persisted) {
            if (matchesRange(entry.getOccurredAt(), from, to)
                    && (eventType == null || eventType == entry.getEventType())) {
                events.add(new TimelineEventResponse(
                        "PERSISTED", "PERSISTED:" + entry.getId(), entry.getId(), entry.getPetId(),
                        entry.getEventType(), entry.getOccurredAt(), entry.getTitle(), entry.getNotes(),
                        parseMetadata(entry), entry.getSource(), entry.getActorUserId(),
                        entry.getCreatedAt(), entry.getUpdatedAt()));
            }
        }
        addDerivedEvents(pet, eventType, from, to, events);

        events.sort(Comparator
                .comparing(TimelineEventResponse::occurredAt, Comparator.reverseOrder())
                .thenComparing(TimelineEventResponse::stableKey));

        Pageable stable = stablePageable(pageable);
        int fromIndex = (int) stable.getOffset();
        int toIndex = Math.min(fromIndex + stable.getPageSize(), events.size());
        List<TimelineEventResponse> page = fromIndex >= events.size()
                ? List.of() : events.subList(fromIndex, toIndex);
        return new PageImpl<>(page, stable, events.size());
    }

    private void addDerivedEvents(Pet pet, PetLifeRecordEventType eventType,
                                  Instant from, Instant to,
                                  List<TimelineEventResponse> events) {
        if (pet.getDateOfBirth() != null) {
            addDerived(events, pet, PetLifeRecordEventType.BIRTH_JOINING_FAMILY,
                    pet.getDateOfBirth().atStartOfDay(ZoneOffset.UTC).toInstant(),
                    "Birth or estimated birth date",
                    eventType, from, to,
                    metadata().put("birthDateEstimated",
                            pet.getBirthDateEstimated() != null && pet.getBirthDateEstimated()));
        }
        if (pet.getAcquisitionDate() != null) {
            addDerived(events, pet, PetLifeRecordEventType.BIRTH_JOINING_FAMILY,
                    pet.getAcquisitionDate().atStartOfDay(ZoneOffset.UTC).toInstant(),
                    "Joined the family",
                    eventType, from, to,
                    metadata().put("acquisitionMethod",
                            pet.getAcquisitionMethod() == null ? null : pet.getAcquisitionMethod().name()));
        }
        addLifecycle(events, pet, "LOST", pet.getLostAt(), "Marked lost");
        addLifecycle(events, pet, "FOUND", pet.getFoundAt(), "Marked found");
        addLifecycle(events, pet, "DECEASED", pet.getDeceasedAt(), "Marked deceased");
        addLifecycle(events, pet, "REHOMED", pet.getRehomedAt(), "Rehomed");

        if (eventType != null || from != null || to != null) {
            events.removeIf(event -> (eventType != null && eventType != event.eventType())
                    || !matchesRange(event.occurredAt(), from, to));
        }
    }

    private void addLifecycle(List<TimelineEventResponse> events, Pet pet,
                              String status, Instant occurredAt, String title) {
        if (occurredAt == null) {
            return;
        }
        addDerived(events, pet, PetLifeRecordEventType.OTHER, occurredAt, title,
                null, null, null, metadata().put("lifecycleStatus", status));
    }

    private void addDerived(List<TimelineEventResponse> events, Pet pet,
                            PetLifeRecordEventType eventType, Instant occurredAt, String title,
                            PetLifeRecordEventType filterType, Instant from, Instant to,
                            ObjectNode metadata) {
        if ((filterType != null && filterType != eventType)
                || !matchesRange(occurredAt, from, to)) {
            return;
        }
        String key = "DERIVED:" + eventType.name() + ":" + title + ":" + occurredAt;
        events.add(new TimelineEventResponse(
                "DERIVED", key, null, pet.getId(), eventType, occurredAt, title, null,
                metadata, PetLifeRecordSource.SYSTEM, null, pet.getCreatedAt(), pet.getUpdatedAt()));
    }

    private JsonNode validateMetadata(JsonNode metadata) {
        if (metadata == null) {
            return objectMapper.createObjectNode();
        }
        if (!metadata.isObject()) {
            throw PetErrors.invalidLifeRecordMetadata();
        }
        if (metadata.toString().length() > 4000) {
            throw PetErrors.invalidLifeRecordMetadata();
        }
        return metadata;
    }

    private void validateWeight(PetLifeRecordEventType eventType, JsonNode metadata) {
        if (eventType != PetLifeRecordEventType.WEIGHT) {
            return;
        }
        JsonNode weight = metadata.get("weightKg");
        if (weight == null) {
            weight = metadata.get("weight");
        }
        if (weight == null) {
            return;
        }
        try {
            BigDecimal value = new BigDecimal(weight.asText());
            if (value.signum() <= 0 || value.compareTo(new BigDecimal("200")) > 0) {
                throw PetErrors.invalidLifeRecordWeight();
            }
        } catch (social.benji.benji_backend_api.pet.domain.exception.PetException e) {
            throw e;
        } catch (RuntimeException e) {
            throw PetErrors.invalidLifeRecordWeight();
        }
    }

    private JsonNode parseMetadata(PetLifeRecordEntry entry) {
        try {
            JsonNode node = objectMapper.readTree(entry.getMetadata());
            return node == null || !node.isObject()
                    ? objectMapper.createObjectNode()
                    : node;
        } catch (IOException e) {
            return objectMapper.createObjectNode();
        }
    }

    private void validateRange(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw PetErrors.invalidLifeRecordDateRange();
        }
    }

    private boolean matchesRange(Instant occurredAt, Instant from, Instant to) {
        return (from == null || !occurredAt.isBefore(from))
                && (to == null || !occurredAt.isAfter(to));
    }

    private Pageable stablePageable(Pageable pageable) {
        int page = Math.max(0, pageable.getPageNumber());
        int size = Math.min(100, Math.max(1, pageable.getPageSize()));
        return PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "occurredAt")
                        .and(Sort.by(Sort.Direction.DESC, "id")));
    }

    private ObjectNode metadata() {
        return objectMapper.createObjectNode();
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.strip();
        return stripped.isEmpty() ? null : stripped;
    }
}
