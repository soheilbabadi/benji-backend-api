package social.benji.benji_backend_api.checkin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import social.benji.benji_backend_api.checkin.api.dto.CreateSymptomRequest;
import social.benji.benji_backend_api.checkin.api.dto.SymptomResponse;
import social.benji.benji_backend_api.checkin.api.dto.UpdateSymptomRequest;
import social.benji.benji_backend_api.checkin.application.impl.SymptomLifeRecordCreator;
import social.benji.benji_backend_api.checkin.application.impl.SymptomServiceImpl;
import social.benji.benji_backend_api.checkin.domain.entity.DailyCheckIn;
import social.benji.benji_backend_api.checkin.domain.entity.Symptom;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomSeverity;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.DailyCheckInRepository;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.SymptomRepository;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.service.PetService;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SymptomServiceTest {
    private SymptomRepository symptomRepository;
    private DailyCheckInRepository checkInRepository;
    private PetService petService;
    private SymptomLifeRecordCreator lifeRecordCreator;
    private SymptomServiceImpl service;

    @BeforeEach
    void setUp() {
        symptomRepository = mock(SymptomRepository.class);
        checkInRepository = mock(DailyCheckInRepository.class);
        petService = mock(PetService.class);
        lifeRecordCreator = mock(SymptomLifeRecordCreator.class);
        service = new SymptomServiceImpl(
                symptomRepository, checkInRepository, petService, lifeRecordCreator);
    }

    @Test
    void createSevereSymptomSavesAndCreatesLifeRecord() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        when(symptomRepository.save(any(Symptom.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SymptomResponse response = service.create(petId,
                new CreateSymptomRequest(null, SymptomType.VOMITING, SymptomSeverity.SEVERE,
                        "Repeated", OffsetDateTime.now(ZoneOffset.UTC).minusHours(1)), ownerId);

        assertThat(response.petId()).isEqualTo(petId);
        assertThat(response.severity()).isEqualTo(SymptomSeverity.SEVERE);
        verify(lifeRecordCreator).createEntry(any(Symptom.class));
    }

    @Test
    void createMildOrModerateSymptomDoesNotCreateLifeRecord() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        when(symptomRepository.save(any(Symptom.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.create(petId, new CreateSymptomRequest(null, SymptomType.COUGH,
                SymptomSeverity.MODERATE, null, OffsetDateTime.now(ZoneOffset.UTC)), ownerId);

        verify(lifeRecordCreator, never()).createEntry(any());
    }

    @Test
    void lifeRecordFailureDoesNotRollbackSavedSymptomResponse() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        when(symptomRepository.save(any(Symptom.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new IllegalStateException("life record failure"))
                .when(lifeRecordCreator).createEntry(any(Symptom.class));

        SymptomResponse response = service.create(petId,
                new CreateSymptomRequest(null, SymptomType.LIMPING, SymptomSeverity.SEVERE,
                        null, OffsetDateTime.now(ZoneOffset.UTC)), ownerId);

        assertThat(response.severity()).isEqualTo(SymptomSeverity.SEVERE);
        verify(symptomRepository).save(any(Symptom.class));
    }

    @Test
    void createValidatesCheckInExistsOwnershipAndPet() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID checkInId = UUID.randomUUID();
        when(checkInRepository.findByIdAndOwnerId(checkInId, ownerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(petId,
                new CreateSymptomRequest(checkInId, SymptomType.OTHER, SymptomSeverity.MILD,
                        null, OffsetDateTime.now(ZoneOffset.UTC)), ownerId))
                .isInstanceOf(BenjiCustomException.ValidationException.class)
                .hasMessageContaining("Check-in not found or not owned");

        DailyCheckIn wrongPet = new DailyCheckIn();
        wrongPet.setPetId(UUID.randomUUID());
        when(checkInRepository.findByIdAndOwnerId(checkInId, ownerId)).thenReturn(Optional.of(wrongPet));
        assertThatThrownBy(() -> service.create(petId,
                new CreateSymptomRequest(checkInId, SymptomType.OTHER, SymptomSeverity.MILD,
                        null, OffsetDateTime.now(ZoneOffset.UTC)), ownerId))
                .isInstanceOf(BenjiCustomException.ValidationException.class)
                .hasMessageContaining("different pet");
        verify(symptomRepository, never()).save(any());
    }

    @Test
    void listAndRangeAndByCheckInReturnResponses() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Symptom symptom = symptom(petId, ownerId);
        PageRequest pageable = PageRequest.of(0, 10);
        when(symptomRepository.findByPetIdOrderByRecordedAtDesc(petId, pageable))
                .thenReturn(new PageImpl<>(List.of(symptom)));
        OffsetDateTime from = OffsetDateTime.now(ZoneOffset.UTC).minusDays(7);
        OffsetDateTime to = OffsetDateTime.now(ZoneOffset.UTC);
        when(symptomRepository.findByPetIdAndRecordedAtBetweenOrderByRecordedAtAsc(petId, from, to))
                .thenReturn(List.of(symptom));
        UUID checkInId = UUID.randomUUID();
        DailyCheckIn checkIn = new DailyCheckIn();
        checkIn.setPetId(petId);
        when(checkInRepository.findByIdAndOwnerId(checkInId, ownerId)).thenReturn(Optional.of(checkIn));
        when(symptomRepository.findByPetIdAndCheckInId(petId, checkInId)).thenReturn(List.of(symptom));

        Page<SymptomResponse> page = service.list(petId, ownerId, null, pageable);
        List<SymptomResponse> range = service.listByDateRange(petId, ownerId, from, to);
        List<SymptomResponse> byCheckIn = service.listByCheckIn(petId, checkInId, ownerId);

        assertThat(page.getContent()).hasSize(1);
        assertThat(range).hasSize(1);
        assertThat(byCheckIn).hasSize(1);
    }

    @Test
    void dateRangeRejectsInvalidRangeAndUpdateDoesNotCreateLifeRecord() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        assertThatThrownBy(() -> service.listByDateRange(petId, ownerId, now, now.minusDays(1)))
                .isInstanceOf(BenjiCustomException.ValidationException.class);

        Symptom symptom = symptom(petId, ownerId);
        when(symptomRepository.findByIdAndOwnerId(symptom.getId(), ownerId))
                .thenReturn(Optional.of(symptom));
        when(symptomRepository.save(symptom)).thenReturn(symptom);

        SymptomResponse response = service.update(petId, symptom.getId(),
                new UpdateSymptomRequest(SymptomType.ITCHING, SymptomSeverity.SEVERE, "", null, null),
                ownerId);

        assertThat(response.severity()).isEqualTo(SymptomSeverity.SEVERE);
        assertThat(symptom.getNotes()).isNull();
        verify(lifeRecordCreator, never()).createEntry(any());
        verify(symptomRepository).save(symptom);
    }

    @Test
    void getByIdWrongPetAndDeleteOnlySymptom() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Symptom symptom = symptom(petId, ownerId);
        when(symptomRepository.findByIdAndOwnerId(symptom.getId(), ownerId))
                .thenReturn(Optional.of(symptom));

        Symptom wrongPet = symptom(UUID.randomUUID(), ownerId);
        wrongPet.setId(symptom.getId());
        when(symptomRepository.findByIdAndOwnerId(symptom.getId(), ownerId))
                .thenReturn(Optional.of(wrongPet));
        assertThatThrownBy(() -> service.getById(petId, symptom.getId(), ownerId))
                .isInstanceOf(BenjiCustomException.ResourceForbiddenException.class);

        when(symptomRepository.findByIdAndOwnerId(symptom.getId(), ownerId))
                .thenReturn(Optional.of(symptom));
        service.delete(petId, symptom.getId(), ownerId);
        verify(symptomRepository).delete(symptom);
        verifyNoInteractions(checkInRepository);
    }

    private Symptom symptom(UUID petId, UUID ownerId) {
        Symptom symptom = new Symptom();
        symptom.setId(UUID.randomUUID());
        symptom.setPetId(petId);
        symptom.setOwnerId(ownerId);
        symptom.setType(SymptomType.COUGH);
        symptom.setSeverity(SymptomSeverity.MILD);
        symptom.setRecordedAt(OffsetDateTime.now(ZoneOffset.UTC).minusHours(1));
        symptom.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return symptom;
    }
}
