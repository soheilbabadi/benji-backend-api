package social.benji.benji_backend_api.pet.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.CreateRequest;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.EntryResponse;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.TimelineResponse;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.UpdateRequest;
import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.domain.PetLifeRecordEntry;
import social.benji.benji_backend_api.pet.domain.exception.PetErrors;
import social.benji.benji_backend_api.pet.repository.PetLifeRecordEntryRepository;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

@Service
public class PetLifeRecordService {

    private final PetService petService;
    private final PetLifeRecordEntryRepository repository;
    private final ObjectMapper objectMapper;

    public PetLifeRecordService(PetService petService,
                                PetLifeRecordEntryRepository repository,
                                ObjectMapper objectMapper) {
        this.petService = petService;
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public EntryResponse create(UUID petId, UUID actorId, CreateRequest request) {
        petService.requireOwnedPet(petId, actorId);
        validateRequest(request.eventType(), request.occurredAt(), request.title(), request.notes(), request.metadata());

        PetLifeRecordEntry entry = PetLifeRecordEntry.builder()
                .petId(petId)
                .eventType(request.eventType())
                .occurredAt(request.occurredAt())
                .title(blankToNull(request.title()))
                .notes(blankToNull(request.notes()))
                .metadata(writeMetadata(request.metadata()))
                .createdBy(actorId)
                .updatedBy(actorId)
                .build();
        return toEntry(repository.save(entry));
    }

    @Transactional(readOnly = true)
    public Page<EntryResponse> list(UUID petId, UUID actorId, PetLifeRecordEventType eventType,
                                    Instant from, Instant to, Pageable pageable) {
        petService.requireOwnedPet(petId, actorId);
        validateRange(from, to);
        Pageable stable = stablePageable(pageable);
        return repository.search(petId, eventType, from, to, stable).map(this::toEntry);
    }

    @Transactional(readOnly = true)
    public List<EntryResponse> findByPetIdAndEventType(
            UUID petId,
            PetLifeRecordEventType eventType) {
        return repository.findByPetId(petId).stream()
                .filter(entry -> eventType == null || entry.getEventType() == eventType)
                .map(this::toEntry)
                .toList();
    }

    @Transactional
    public EntryResponse update(UUID petId, UUID entryId, UUID actorId, UpdateRequest request) {
        petService.requireOwnedPet(petId, actorId);
        PetLifeRecordEntry entry = repository.findByIdAndPetId(entryId, petId)
                .orElseThrow(PetErrors::lifeRecordEntryNotFound);

        Instant occurredAt = request.occurredAt() != null ? request.occurredAt() : entry.getOccurredAt();
        String title = request.title() != null ? blankToNull(request.title()) : entry.getTitle();
        String notes = request.notes() != null ? blankToNull(request.notes()) : entry.getNotes();
        Map<String, Object> metadata = request.metadata() != null
                ? request.metadata() : readMetadata(entry.getMetadata());
        validateRequest(entry.getEventType(), occurredAt, title, notes, metadata);

        entry.setOccurredAt(occurredAt);
        entry.setTitle(title);
        entry.setNotes(notes);
        entry.setMetadata(writeMetadata(metadata));
        entry.setUpdatedBy(actorId);
        return toEntry(entry);
    }

    @Transactional
    public void delete(UUID petId, UUID entryId, UUID actorId) {
        petService.requireOwnedPet(petId, actorId);
        PetLifeRecordEntry entry = repository.findByIdAndPetId(entryId, petId)
                .orElseThrow(PetErrors::lifeRecordEntryNotFound);
        repository.delete(entry);
    }

    @Transactional(readOnly = true)
    public Page<TimelineResponse> timeline(UUID petId, UUID actorId, PetLifeRecordEventType eventType,
                                           Instant from, Instant to, Pageable pageable) {
        Pet pet = petService.requireOwnedPet(petId, actorId);
        validateRange(from, to);

        List<TimelineResponse> events = new ArrayList<>();
        for (PetLifeRecordEntry entry : repository.findByPetId(petId)) {
            if (matches(entry.getEventType(), entry.getOccurredAt(), eventType, from, to)) {
                events.add(toTimeline(entry));
            }
        }
        events.addAll(derivedEvents(pet, eventType, from, to));

        events.sort(Comparator
                .comparing(TimelineResponse::occurredAt, Comparator.reverseOrder())
                .thenComparing(TimelineResponse::source)
                .thenComparing(TimelineResponse::id));

        Pageable stable = stablePageable(pageable);
        int offset = stable.getPageNumber() * stable.getPageSize();
        int fromIndex = Math.min(offset, events.size());
        int toIndex = Math.min(offset + stable.getPageSize(), events.size());
        return new PageImpl<>(events.subList(fromIndex, toIndex), stable, events.size());
    }

    private List<TimelineResponse> derivedEvents(Pet pet, PetLifeRecordEventType eventType,
                                                  Instant from, Instant to) {
        List<TimelineResponse> events = new ArrayList<>();
        if (pet.getDateOfBirth() != null) {
            addDerived(events, "PROFILE:BIRTH", PetLifeRecordEventType.BIRTH_JOINING_FAMILY,
                    pet.getDateOfBirth().atStartOfDay(ZoneOffset.UTC).toInstant(),
                    "Birth", eventType, from, to);
        }
        if (pet.getAcquisitionDate() != null) {
            addDerived(events, "PROFILE:ACQUISITION", PetLifeRecordEventType.BIRTH_JOINING_FAMILY,
                    pet.getAcquisitionDate().atStartOfDay(ZoneOffset.UTC).toInstant(),
                    "Joined family", eventType, from, to);
        }
        addDerived(events, "PROFILE:LOST", PetLifeRecordEventType.OTHER, pet.getLostAt(),
                "Marked lost", eventType, from, to);
        addDerived(events, "PROFILE:FOUND", PetLifeRecordEventType.OTHER, pet.getFoundAt(),
                "Marked found", eventType, from, to);
        addDerived(events, "PROFILE:REHOMED", PetLifeRecordEventType.OTHER, pet.getRehomedAt(),
                "Rehomed", eventType, from, to);
        addDerived(events, "PROFILE:DECEASED", PetLifeRecordEventType.OTHER, pet.getDeceasedAt(),
                "Deceased", eventType, from, to);
        return events;
    }

    private void addDerived(List<TimelineResponse> events, String id,
                            PetLifeRecordEventType type, Instant occurredAt, String title,
                            PetLifeRecordEventType filter, Instant from, Instant to) {
        if (occurredAt != null && matches(type, occurredAt, filter, from, to)) {
            events.add(new TimelineResponse(id, type, occurredAt, title, null, Map.of(),
                    "PROFILE", null, null, null));
        }
    }

    private boolean matches(PetLifeRecordEventType type, Instant occurredAt,
                            PetLifeRecordEventType eventType, Instant from, Instant to) {
        return (eventType == null || type == eventType)
                && (from == null || !occurredAt.isBefore(from))
                && (to == null || !occurredAt.isAfter(to));
    }

    private Pageable stablePageable(Pageable pageable) {
        int page = Math.max(pageable.getPageNumber(), 0);
        int size = pageable.getPageSize();
        if (size < 1) {
            size = 20;
        }
        if (size > 100) {
            size = 100;
        }
        return PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("occurredAt"), Sort.Order.asc("id")));
    }

    private EntryResponse toEntry(PetLifeRecordEntry entry) {
        return new EntryResponse(entry.getId(), entry.getEventType(), entry.getOccurredAt(),
                entry.getTitle(), entry.getNotes(), readMetadata(entry.getMetadata()),
                "PERSISTED", entry.getCreatedAt(), entry.getUpdatedAt());
    }

    private TimelineResponse toTimeline(PetLifeRecordEntry entry) {
        return new TimelineResponse("PERSISTED:" + entry.getId(), entry.getEventType(),
                entry.getOccurredAt(), entry.getTitle(), entry.getNotes(),
                readMetadata(entry.getMetadata()), "PERSISTED", entry.getId(),
                entry.getCreatedAt(), entry.getUpdatedAt());
    }

    private void validateRequest(PetLifeRecordEventType eventType, Instant occurredAt,
                                 String title, String notes, Map<String, Object> metadata) {
        if (eventType == null) {
            throw PetErrors.lifeRecordValidation("Event type is required.");
        }
        if (occurredAt == null) {
            throw PetErrors.lifeRecordValidation("Occurrence time is required.");
        }
        if (title != null && title.length() > 200) {
            throw PetErrors.lifeRecordValidation("Title must not exceed 200 characters.");
        }
        if (notes != null && notes.length() > 5000) {
            throw PetErrors.lifeRecordValidation("Notes must not exceed 5000 characters.");
        }
        if (eventType == PetLifeRecordEventType.WEIGHT) {
            if (metadata == null) {
                throw PetErrors.lifeRecordValidation("Weight metadata must include weightKg.");
            }
            Object value = metadata.get("weightKg");
            if (value == null) {
                throw PetErrors.lifeRecordValidation("Weight metadata must include weightKg.");
            }
            String weightText = value.toString();
            if (weightText.length() > 1024
                    || !weightText.matches("^[0-9]+([.][0-9]+)?$")) {
                throw PetErrors.invalidLifeRecordWeight();
            }
            try {
                BigDecimal weight = new BigDecimal(weightText);
                if (weight.signum() <= 0 || weight.compareTo(new BigDecimal("200")) >= 0) {
                    throw PetErrors.invalidLifeRecordWeight();
                }
            } catch (NumberFormatException e) {
                throw PetErrors.invalidLifeRecordWeight();
            }
        }
    }

    private void validateRange(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw PetErrors.lifeRecordValidation("The from time must not be after the to time.");
        }
    }

    private String writeMetadata(Map<String, Object> metadata) {
        if (metadata == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (Exception e) {
            throw PetErrors.lifeRecordValidation("Metadata must be a valid JSON object.");
        }
    }

    private Map<String, Object> readMetadata(String metadata) {
        if (metadata == null || metadata.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(metadata, new TypeReference<>() {});
        } catch (Exception e) {
            throw PetErrors.lifeRecordValidation("Stored metadata is malformed.");
        }
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.strip();
        return stripped.isEmpty() ? null : stripped;
    }
}
