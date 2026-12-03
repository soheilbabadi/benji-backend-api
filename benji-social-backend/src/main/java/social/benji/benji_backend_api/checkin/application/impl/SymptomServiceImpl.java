package social.benji.benji_backend_api.checkin.application.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.checkin.api.dto.CreateSymptomRequest;
import social.benji.benji_backend_api.checkin.api.dto.SymptomResponse;
import social.benji.benji_backend_api.checkin.api.dto.SymptomTrendPoint;
import social.benji.benji_backend_api.checkin.api.dto.SymptomTrendResponse;
import social.benji.benji_backend_api.checkin.api.dto.UpdateSymptomRequest;
import social.benji.benji_backend_api.checkin.application.SymptomService;
import social.benji.benji_backend_api.checkin.domain.entity.DailyCheckIn;
import social.benji.benji_backend_api.checkin.domain.entity.Symptom;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomSeverity;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.DailyCheckInRepository;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.SymptomRepository;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SymptomServiceImpl implements SymptomService {

    private final SymptomRepository symptomRepository;
    private final DailyCheckInRepository dailyCheckInRepository;
    private final PetService petService;
    private final SymptomLifeRecordCreator symptomLifeRecordCreator;

    @Override
    @Transactional
    public SymptomResponse create(UUID petId, CreateSymptomRequest request, UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        if (request.checkInId() != null) {
            DailyCheckIn checkIn = dailyCheckInRepository
                    .findByIdAndOwnerId(request.checkInId(), callerId)
                    .orElseThrow(() -> new BenjiCustomException.ValidationException(
                            "Check-in not found or not owned"));
            if (!checkIn.getPetId().equals(petId)) {
                throw new BenjiCustomException.ValidationException(
                        "Check-in belongs to a different pet");
            }
        }

        Symptom symptom = new Symptom();
        symptom.setId(UUID.randomUUID());
        symptom.setPetId(petId);
        symptom.setOwnerId(callerId);
        symptom.setCheckInId(request.checkInId());
        symptom.setType(request.type());
        symptom.setSeverity(request.severity());
        symptom.setNotes(request.notes());
        symptom.setRecordedAt(request.recordedAt());
        Symptom saved = symptomRepository.save(symptom);
        if (saved.getSeverity() == SymptomSeverity.SEVERE) {
            try {
                symptomLifeRecordCreator.createEntry(saved);
            } catch (RuntimeException e) {
                log.warn(
                        "Failed to create PetLifeRecordEntry for symptom id={}",
                        saved.getId(),
                        e);
            }
        }
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SymptomResponse getById(UUID petId, UUID symptomId, UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        Symptom symptom = requireOwnedSymptom(symptomId, callerId);
        if (!symptom.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
        return toResponse(symptom);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SymptomResponse> list(
            UUID petId,
            UUID callerId,
            SymptomType typeFilter,
            Pageable pageable) {
        petService.requireOwnedPet(petId, callerId);
        if (typeFilter == null) {
            return symptomRepository
                    .findByPetIdOrderByRecordedAtDesc(petId, pageable)
                    .map(this::toResponse);
        }
        return symptomRepository
                .findByPetIdAndTypeOrderByRecordedAtDesc(petId, typeFilter, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SymptomResponse> listByDateRange(
            UUID petId,
            UUID callerId,
            OffsetDateTime from,
            OffsetDateTime to) {
        petService.requireOwnedPet(petId, callerId);
        if (from.isAfter(to)) {
            throw new BenjiCustomException.ValidationException("Invalid date range");
        }
        return symptomRepository
                .findByPetIdAndRecordedAtBetweenOrderByRecordedAtAsc(petId, from, to)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SymptomResponse> listByCheckIn(
            UUID petId,
            UUID checkInId,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        DailyCheckIn checkIn = dailyCheckInRepository.findByIdAndOwnerId(checkInId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Daily check-in not found"));
        if (!checkIn.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
        return symptomRepository.findByPetIdAndCheckInId(petId, checkInId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public SymptomResponse update(
            UUID petId,
            UUID symptomId,
            UpdateSymptomRequest request,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        Symptom symptom = requireOwnedSymptom(symptomId, callerId);
        if (!symptom.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }

        if (request.checkInId() != null) {
            DailyCheckIn checkIn = dailyCheckInRepository
                    .findByIdAndOwnerId(request.checkInId(), callerId)
                    .orElseThrow(() -> new BenjiCustomException.ValidationException(
                            "Check-in not found or not owned"));
            if (!checkIn.getPetId().equals(petId)) {
                throw new BenjiCustomException.ValidationException(
                        "Check-in belongs to a different pet");
            }
            symptom.setCheckInId(request.checkInId());
        }
        if (request.type() != null) {
            symptom.setType(request.type());
        }
        if (request.severity() != null) {
            symptom.setSeverity(request.severity());
        }
        if (request.notes() != null) {
            symptom.setNotes(request.notes().isEmpty() ? null : request.notes());
        }
        if (request.recordedAt() != null) {
            symptom.setRecordedAt(request.recordedAt());
        }
        return toResponse(symptomRepository.save(symptom));
    }

    @Override
    @Transactional
    public void delete(UUID petId, UUID symptomId, UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        Symptom symptom = requireOwnedSymptom(symptomId, callerId);
        if (!symptom.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
        symptomRepository.delete(symptom);
    }

    @Override
    @Transactional(readOnly = true)
    public SymptomTrendResponse getTrend(
            UUID petId,
            UUID callerId,
            OffsetDateTime from,
            OffsetDateTime to,
            ChartPeriod period) {
        petService.requireOwnedPet(petId, callerId);
        if (from.isAfter(to)) {
            throw new BenjiCustomException.ValidationException("Invalid date range");
        }
        if (from.isBefore(to.minusYears(1))) {
            throw new BenjiCustomException.ValidationException(
                    "Trend range cannot exceed 1 year");
        }

        List<Symptom> symptoms = symptomRepository
                .findByPetIdAndRecordedAtBetweenOrderByRecordedAtAsc(petId, from, to);
        Map<OffsetDateTime, Map<SymptomType, Long>> bucketCounts = new TreeMap<>();
        Map<SymptomType, Long> totalCountByType = new LinkedHashMap<>();
        for (Symptom symptom : symptoms) {
            OffsetDateTime bucket = periodStart(symptom.getRecordedAt(), period);
            bucketCounts.computeIfAbsent(bucket, key -> new TreeMap<>(
                            Comparator.comparing(SymptomType::name)))
                    .merge(symptom.getType(), 1L, Long::sum);
            totalCountByType.merge(symptom.getType(), 1L, Long::sum);
        }

        List<SymptomTrendPoint> points = new ArrayList<>();
        for (Map.Entry<OffsetDateTime, Map<SymptomType, Long>> bucketEntry
                : bucketCounts.entrySet()) {
            for (Map.Entry<SymptomType, Long> typeEntry
                    : bucketEntry.getValue().entrySet()) {
                points.add(new SymptomTrendPoint(
                        periodLabel(bucketEntry.getKey(), period),
                        bucketEntry.getKey(),
                        typeEntry.getKey(),
                        typeEntry.getValue()));
            }
        }

        Map<SymptomType, Long> sortedTotals = totalCountByType.entrySet().stream()
                .sorted(Map.Entry.<SymptomType, Long>comparingByValue(
                                Comparator.reverseOrder())
                        .thenComparing(entry -> entry.getKey().name()))
                .collect(java.util.stream.Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new));
        List<SymptomType> mostFrequentTypes = sortedTotals.keySet().stream()
                .limit(3)
                .toList();

        return new SymptomTrendResponse(
                from,
                to,
                points,
                sortedTotals,
                mostFrequentTypes);
    }

    private Symptom requireOwnedSymptom(UUID symptomId, UUID callerId) {
        return symptomRepository.findByIdAndOwnerId(symptomId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Symptom not found"));
    }

    private OffsetDateTime periodStart(OffsetDateTime recordedAt, ChartPeriod period) {
        OffsetDateTime utcRecordedAt = recordedAt.withOffsetSameInstant(ZoneOffset.UTC);
        LocalDate date = utcRecordedAt.toLocalDate();
        return switch (period) {
            case DAILY -> OffsetDateTime.of(
                    date,
                    java.time.LocalTime.MIDNIGHT,
                    ZoneOffset.UTC);
            case WEEKLY -> {
                LocalDate monday = date.with(
                        TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                yield OffsetDateTime.of(
                        monday,
                        java.time.LocalTime.MIDNIGHT,
                        ZoneOffset.UTC);
            }
            case MONTHLY -> OffsetDateTime.of(
                    date.withDayOfMonth(1),
                    java.time.LocalTime.MIDNIGHT,
                    ZoneOffset.UTC);
        };
    }

    private String periodLabel(OffsetDateTime periodStart, ChartPeriod period) {
        LocalDate date = periodStart.toLocalDate();
        return switch (period) {
            case DAILY -> date.toString();
            case WEEKLY -> date.get(IsoFields.WEEK_BASED_YEAR)
                    + "-W"
                    + String.format("%02d", date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
            case MONTHLY -> date.getYear() + "-" + String.format("%02d", date.getMonthValue());
        };
    }

    private SymptomResponse toResponse(Symptom symptom) {
        return new SymptomResponse(
                symptom.getId(),
                symptom.getPetId(),
                symptom.getCheckInId(),
                symptom.getType(),
                symptom.getSeverity(),
                symptom.getNotes(),
                symptom.getRecordedAt(),
                symptom.getCreatedAt());
    }
}
