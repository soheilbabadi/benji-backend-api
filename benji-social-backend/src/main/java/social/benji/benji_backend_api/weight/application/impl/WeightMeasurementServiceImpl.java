package social.benji.benji_backend_api.weight.application.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.repository.PetRepository;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.weight.api.dto.CreateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.api.dto.UpdateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.api.dto.WeightMeasurementResponse;
import social.benji.benji_backend_api.weight.api.dto.WeightChartPointResponse;
import social.benji.benji_backend_api.weight.api.dto.WeightChartResponse;
import social.benji.benji_backend_api.weight.application.WeightMeasurementService;
import social.benji.benji_backend_api.weight.domain.entity.WeightMeasurement;
import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;
import social.benji.benji_backend_api.weight.infrastructure.persistence.repository.WeightMeasurementRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeightMeasurementServiceImpl implements WeightMeasurementService {

    private final WeightMeasurementRepository weightMeasurementRepository;
    private final PetService petService;
    private final PetRepository petRepository;
    private final WeightLifeRecordCreator weightLifeRecordCreator;

    @Override
    @Transactional
    public WeightMeasurementResponse create(
            UUID petId,
            CreateWeightMeasurementRequest request,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);

        WeightMeasurement measurement = new WeightMeasurement();
        measurement.setId(UUID.randomUUID());
        measurement.setPetId(petId);
        measurement.setOwnerId(callerId);
        measurement.setWeightKg(request.weightKg());
        measurement.setMeasuredAt(request.measuredAt());
        measurement.setNotes(request.notes());
        WeightMeasurement saved = weightMeasurementRepository.save(measurement);

        WeightMeasurement latest = weightMeasurementRepository
                .findTopByPetIdOrderByMeasuredAtDesc(petId)
                .orElse(null);
        if (latest != null && latest.getId().equals(saved.getId())) {
            updatePetWeight(petId, callerId, saved.getWeightKg());
        }

        try {
            weightLifeRecordCreator.createEntry(saved);
        } catch (RuntimeException e) {
            log.warn(
                    "Failed to create PetLifeRecordEntry for weight measurement id={}",
                    saved.getId(),
                    e);
        }

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public WeightMeasurementResponse getById(
            UUID petId,
            UUID measurementId,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        WeightMeasurement measurement = weightMeasurementRepository
                .findByIdAndOwnerId(measurementId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Weight measurement not found"));
        if (!measurement.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
        return toResponse(measurement);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WeightMeasurementResponse> list(
            UUID petId,
            UUID callerId,
            Pageable pageable) {
        petService.requireOwnedPet(petId, callerId);
        return weightMeasurementRepository
                .findByPetIdOrderByMeasuredAtDesc(petId, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WeightMeasurementResponse> listByDateRange(
            UUID petId,
            UUID callerId,
            java.time.OffsetDateTime from,
            java.time.OffsetDateTime to) {
        petService.requireOwnedPet(petId, callerId);
        if (from.isAfter(to)) {
            throw new BenjiCustomException.ValidationException(
                    "\"from\" must be before or equal to \"to\"");
        }
        return weightMeasurementRepository
                .findByPetIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(petId, from, to)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public WeightMeasurementResponse update(
            UUID petId,
            UUID measurementId,
            UpdateWeightMeasurementRequest request,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        WeightMeasurement measurement = weightMeasurementRepository
                .findByIdAndOwnerId(measurementId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Weight measurement not found"));
        if (!measurement.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }

        boolean measuredAtChanged = request.measuredAt() != null
                && !Objects.equals(measurement.getMeasuredAt(), request.measuredAt());

        if (request.weightKg() != null) {
            measurement.setWeightKg(request.weightKg());
        }
        if (measuredAtChanged) {
            measurement.setMeasuredAt(request.measuredAt());
        }
        if (request.notes() != null) {
            measurement.setNotes(request.notes().isEmpty() ? null : request.notes());
        }

        WeightMeasurement saved = weightMeasurementRepository.save(measurement);
        WeightMeasurement latest = weightMeasurementRepository
                .findTopByPetIdOrderByMeasuredAtDesc(petId)
                .orElse(null);
        if (latest != null && latest.getId().equals(saved.getId())) {
            updatePetWeight(petId, callerId, saved.getWeightKg());
        }
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID petId, UUID measurementId, UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        WeightMeasurement measurement = weightMeasurementRepository
                .findByIdAndOwnerId(measurementId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Weight measurement not found"));
        if (!measurement.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }

        boolean wasLatest = weightMeasurementRepository
                .findTopByPetIdOrderByMeasuredAtDesc(petId)
                .map(latest -> latest.getId().equals(measurementId))
                .orElse(false);
        weightMeasurementRepository.delete(measurement);

        if (wasLatest) {
            weightMeasurementRepository
                    .findTopByPetIdOrderByMeasuredAtDesc(petId)
                    .ifPresent(latest -> updatePetWeight(
                            petId,
                            callerId,
                            latest.getWeightKg()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public WeightChartResponse getChart(
            UUID petId,
            UUID callerId,
            ChartPeriod period,
            OffsetDateTime from,
            OffsetDateTime to) {
        petService.requireOwnedPet(petId, callerId);
        if (from.isAfter(to)) {
            throw new BenjiCustomException.ValidationException("Invalid date range");
        }
        if (from.isBefore(to.minusYears(5))) {
            throw new BenjiCustomException.ValidationException(
                    "Date range cannot exceed 5 years");
        }

        List<WeightMeasurement> measurements = weightMeasurementRepository
                .findByPetIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(petId, from, to);
        if (measurements.isEmpty()) {
            return new WeightChartResponse(
                    period,
                    from,
                    to,
                    List.of(),
                    null,
                    null,
                    null,
                    null);
        }

        Map<OffsetDateTime, List<WeightMeasurement>> buckets = new TreeMap<>();
        for (WeightMeasurement measurement : measurements) {
            OffsetDateTime periodStart = periodStart(measurement, period);
            buckets.computeIfAbsent(periodStart, key -> new ArrayList<>())
                    .add(measurement);
        }

        List<WeightChartPointResponse> points = buckets.entrySet().stream()
                .map(entry -> chartPoint(entry.getKey(), entry.getValue(), period))
                .toList();

        BigDecimal overallMin = measurements.stream()
                .map(WeightMeasurement::getWeightKg)
                .min(BigDecimal::compareTo)
                .orElse(null);
        BigDecimal overallMax = measurements.stream()
                .map(WeightMeasurement::getWeightKg)
                .max(BigDecimal::compareTo)
                .orElse(null);
        WeightMeasurement latest = measurements.get(measurements.size() - 1);

        return new WeightChartResponse(
                period,
                from,
                to,
                points,
                overallMin,
                overallMax,
                latest.getWeightKg(),
                latest.getMeasuredAt());
    }

    private OffsetDateTime periodStart(
            WeightMeasurement measurement,
            ChartPeriod period) {
        OffsetDateTime utcMeasurement = measurement.getMeasuredAt()
                .withOffsetSameInstant(ZoneOffset.UTC);
        LocalDate date = utcMeasurement.toLocalDate();
        return switch (period) {
            case DAILY -> OffsetDateTime.of(
                    date,
                    java.time.LocalTime.MIDNIGHT,
                    ZoneOffset.UTC);
            case WEEKLY -> {
                LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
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

    private WeightChartPointResponse chartPoint(
            OffsetDateTime periodStart,
            List<WeightMeasurement> measurements,
            ChartPeriod period) {
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal min = measurements.get(0).getWeightKg();
        BigDecimal max = measurements.get(0).getWeightKg();
        for (WeightMeasurement measurement : measurements) {
            BigDecimal weight = measurement.getWeightKg();
            sum = sum.add(weight);
            if (weight.compareTo(min) < 0) {
                min = weight;
            }
            if (weight.compareTo(max) > 0) {
                max = weight;
            }
        }
        BigDecimal average = sum.divide(
                BigDecimal.valueOf(measurements.size()),
                2,
                RoundingMode.HALF_UP);
        return new WeightChartPointResponse(
                periodLabel(periodStart, period),
                periodStart,
                average,
                min,
                max,
                measurements.size());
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

    private void updatePetWeight(UUID petId, UUID callerId, java.math.BigDecimal weightKg) {
        Pet pet = petRepository.findByIdAndOwnerId(petId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Pet not found"));
        pet.setCurrentWeightKg(weightKg);
        petRepository.save(pet);
    }

    private WeightMeasurementResponse toResponse(WeightMeasurement measurement) {
        return new WeightMeasurementResponse(
                measurement.getId(),
                measurement.getPetId(),
                measurement.getWeightKg(),
                measurement.getMeasuredAt(),
                measurement.getNotes(),
                measurement.getCreatedAt());
    }
}
