package social.benji.benji_backend_api.weight;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.repository.PetRepository;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.weight.api.dto.CreateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.api.dto.UpdateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.api.dto.WeightMeasurementResponse;
import social.benji.benji_backend_api.weight.application.impl.WeightLifeRecordCreator;
import social.benji.benji_backend_api.weight.application.impl.WeightMeasurementServiceImpl;
import social.benji.benji_backend_api.weight.domain.entity.WeightMeasurement;
import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;
import social.benji.benji_backend_api.weight.infrastructure.persistence.repository.WeightMeasurementRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WeightMeasurementServiceTest {
    private WeightMeasurementRepository repository;
    private PetService petService;
    private PetRepository petRepository;
    private WeightLifeRecordCreator lifeRecordCreator;
    private WeightMeasurementServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(WeightMeasurementRepository.class);
        petService = mock(PetService.class);
        petRepository = mock(PetRepository.class);
        lifeRecordCreator = mock(WeightLifeRecordCreator.class);
        service = new WeightMeasurementServiceImpl(repository, petService, petRepository, lifeRecordCreator);
    }

    @Test
    void createSavesMeasurementUpdatesLatestPetWeightAndCreatesLifeRecord() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        OffsetDateTime measuredAt = OffsetDateTime.now(ZoneOffset.UTC).minusDays(1);
        CreateWeightMeasurementRequest request =
                new CreateWeightMeasurementRequest(new BigDecimal("12.35"), measuredAt, "after meal");
        when(repository.save(any(WeightMeasurement.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Pet pet = Pet.builder().id(petId).ownerId(ownerId).name("Milo").build();
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.of(pet));
        when(repository.findTopByPetIdOrderByMeasuredAtDesc(petId)).thenReturn(Optional.empty());

        WeightMeasurementResponse response = service.create(petId, request, ownerId);

        assertThat(response.petId()).isEqualTo(petId);
        assertThat(response.weightKg()).isEqualByComparingTo("12.35");
        verify(petService).requireOwnedPet(petId, ownerId);
        verify(repository).save(any(WeightMeasurement.class));
        verify(lifeRecordCreator).createEntry(any(WeightMeasurement.class));
    }

    @Test
    void createUpdatesPetSnapshotWhenSavedMeasurementIsLatest() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        WeightMeasurement saved = measurement(petId, ownerId, "15.20");
        when(repository.save(any())).thenReturn(saved);
        when(repository.findTopByPetIdOrderByMeasuredAtDesc(petId)).thenReturn(Optional.of(saved));
        Pet pet = Pet.builder().id(petId).ownerId(ownerId).name("Milo").build();
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.of(pet));

        service.create(petId,
                new CreateWeightMeasurementRequest(new BigDecimal("15.20"),
                        OffsetDateTime.now(ZoneOffset.UTC).minusHours(1), null),
                ownerId);

        assertThat(pet.getCurrentWeightKg()).isEqualByComparingTo("15.20");
        verify(petRepository).save(pet);
    }

    @Test
    void getByIdRejectsWrongPetAndUnknownOwnerMeasurement() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID(), measurementId = UUID.randomUUID();
        when(repository.findByIdAndOwnerId(measurementId, ownerId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(petId, measurementId, ownerId))
                .isInstanceOf(BenjiCustomException.ResourceNotFoundException.class);

        WeightMeasurement wrongPet = measurement(UUID.randomUUID(), ownerId, "10.00");
        wrongPet.setId(measurementId);
        when(repository.findByIdAndOwnerId(measurementId, ownerId)).thenReturn(Optional.of(wrongPet));
        assertThatThrownBy(() -> service.getById(petId, measurementId, ownerId))
                .isInstanceOf(BenjiCustomException.ResourceForbiddenException.class);
    }

    @Test
    void listReturnsPagedResponses() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        WeightMeasurement measurement = measurement(petId, ownerId, "11.50");
        when(repository.findByPetIdOrderByMeasuredAtDesc(petId, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(measurement)));

        Page<WeightMeasurementResponse> page =
                service.list(petId, ownerId, PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).weightKg()).isEqualByComparingTo("11.50");
    }

    @Test
    void dateRangeRejectsFromAfterTo() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        assertThatThrownBy(() -> service.listByDateRange(petId, ownerId, now, now.minusDays(1)))
                .isInstanceOf(BenjiCustomException.ValidationException.class);
        verify(repository, never()).findByPetIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(any(), any(), any());
    }

    @Test
    void updateChangesValuesAndPetSnapshotWhenLatest() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        WeightMeasurement measurement = measurement(petId, ownerId, "10.00");
        when(repository.findByIdAndOwnerId(measurement.getId(), ownerId)).thenReturn(Optional.of(measurement));
        when(repository.save(measurement)).thenReturn(measurement);
        when(repository.findTopByPetIdOrderByMeasuredAtDesc(petId)).thenReturn(Optional.of(measurement));
        Pet pet = Pet.builder().id(petId).ownerId(ownerId).name("Milo").build();
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.of(pet));

        WeightMeasurementResponse response = service.update(petId, measurement.getId(),
                new UpdateWeightMeasurementRequest(new BigDecimal("18.00"), null, ""), ownerId);

        assertThat(response.weightKg()).isEqualByComparingTo("18.00");
        assertThat(measurement.getNotes()).isNull();
        assertThat(pet.getCurrentWeightKg()).isEqualByComparingTo("18.00");
    }

    @Test
    void deleteLatestUpdatesSnapshotToNextLatest() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        WeightMeasurement latest = measurement(petId, ownerId, "20.00");
        WeightMeasurement next = measurement(petId, ownerId, "19.00");
        when(repository.findByIdAndOwnerId(latest.getId(), ownerId)).thenReturn(Optional.of(latest));
        when(repository.findTopByPetIdOrderByMeasuredAtDesc(petId))
                .thenReturn(Optional.of(latest), Optional.of(next));
        Pet pet = Pet.builder().id(petId).ownerId(ownerId).name("Milo").build();
        when(petRepository.findByIdAndOwnerId(petId, ownerId)).thenReturn(Optional.of(pet));

        service.delete(petId, latest.getId(), ownerId);

        verify(repository).delete(latest);
        assertThat(pet.getCurrentWeightKg()).isEqualByComparingTo("19.00");
    }

    @Test
    void chartAggregatesDailyPointsAndStatistics() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(2);
        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);
        WeightMeasurement one = measurement(petId, ownerId, "10.00");
        one.setMeasuredAt(from.plusHours(1));
        WeightMeasurement two = measurement(petId, ownerId, "12.00");
        two.setMeasuredAt(from.plusHours(2));
        when(repository.findByPetIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(petId, from, to))
                .thenReturn(List.of(one, two));

        var chart = service.getChart(petId, ownerId, ChartPeriod.DAILY, from, to);

        assertThat(chart.points()).hasSize(1);
        assertThat(chart.points().get(0).averageWeightKg()).isEqualByComparingTo("11.00");
        assertThat(chart.overallMinWeightKg()).isEqualByComparingTo("10.00");
        assertThat(chart.overallMaxWeightKg()).isEqualByComparingTo("12.00");
    }

    private WeightMeasurement measurement(UUID petId, UUID ownerId, String weight) {
        WeightMeasurement measurement = new WeightMeasurement();
        measurement.setId(UUID.randomUUID());
        measurement.setPetId(petId);
        measurement.setOwnerId(ownerId);
        measurement.setWeightKg(new BigDecimal(weight));
        measurement.setMeasuredAt(OffsetDateTime.now(ZoneOffset.UTC).minusHours(1));
        return measurement;
    }
}
