package social.benji.benji_backend_api.consultation.story;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationAnswer;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.dto.AppendConsultationToPetLifeRecordRequest;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertProfileJpaRepository;
import social.benji.benji_backend_api.consultation.mapper.ConsultationMapper;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.consultation.security.ConsultationAuthorizationService;
import social.benji.benji_backend_api.consultation.service.impl.ConsultationServiceImpl;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.CreateRequest;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.EntryResponse;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Story8PetLifeRecordAppendTest {

    @Mock private ConsultationRepository consultationRepository;
    @Mock private ConsultationMapper consultationMapper;
    @Mock private ConsultationAuthorizationService authorization;
    @Mock private PetService petService;
    @Mock private ExpertProfileJpaRepository expertProfileRepository;
    @Mock private PetLifeRecordService petLifeRecordService;

    private ConsultationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ConsultationServiceImpl(
                consultationRepository, consultationMapper, authorization,
                petService, expertProfileRepository, petLifeRecordService);
    }

    @Test
    void rejectsNonOwner() {
        Consultation consultation = consultation("ANSWERED");
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));
        when(authorization.requireOwner("consultation-id"))
                .thenThrow(new BenjiCustomException.ResourceForbiddenException("Forbidden"));

        assertThrows(BenjiCustomException.ResourceForbiddenException.class,
                () -> service.appendToPetLifeRecord("public-id",
                        request(true, false, false, null), "owner-id"));
    }

    @Test
    void rejectsConsultationNotAnsweredOrClosed() {
        Consultation consultation = consultation("SUBMITTED");
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));

        assertThrows(BenjiCustomException.ValidationException.class,
                () -> service.appendToPetLifeRecord("public-id",
                        request(true, false, false, null), "owner-id"));
    }

    @Test
    void rejectsConsultationWithoutPetId() {
        Consultation consultation = consultation("ANSWERED");
        consultation.setPetId(null);
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));

        assertThrows(BenjiCustomException.ValidationException.class,
                () -> service.appendToPetLifeRecord("public-id",
                        request(true, false, false, null), "owner-id"));
    }

    @Test
    void rejectsRequestWithNoSectionsOrNotes() {
        Consultation consultation = consultation("ANSWERED");
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));

        assertThrows(BenjiCustomException.ValidationException.class,
                () -> service.appendToPetLifeRecord("public-id",
                        request(false, false, false, "  "), "owner-id"));
    }

    @Test
    void rejectsConsultationWithNoAnswer() {
        Consultation consultation = consultation("ANSWERED");
        consultation.setAnswer(null);
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));

        assertThrows(BenjiCustomException.ValidationException.class,
                () -> service.appendToPetLifeRecord("public-id",
                        request(true, false, false, null), "owner-id"));
    }

    @Test
    void buildsDescriptionFromSelectedSections() {
        Consultation consultation = consultation("ANSWERED");
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));
        when(petLifeRecordService.findByPetIdAndEventType(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                PetLifeRecordEventType.VETERINARY_VISIT)).thenReturn(List.of());
        EntryResponse created = entryResponse("Assessment: Skin irritation");
        when(petLifeRecordService.create(any(UUID.class), any(UUID.class), any(CreateRequest.class)))
                .thenReturn(created);

        service.appendToPetLifeRecord("public-id",
                request(true, false, false, null),
                "22222222-2222-2222-2222-222222222222");

        ArgumentCaptor<CreateRequest> captor = ArgumentCaptor.forClass(CreateRequest.class);
        verify(petLifeRecordService).create(any(UUID.class), any(UUID.class), captor.capture());
        assertTrue(captor.getValue().notes().contains("Assessment: Skin irritation"));
        assertTrue(captor.getValue().notes().contains("Consultation result [public-id]"));
    }

    @Test
    void appendsOwnerNotes() {
        Consultation consultation = consultation("ANSWERED");
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));
        when(petLifeRecordService.findByPetIdAndEventType(
                any(UUID.class), eq(PetLifeRecordEventType.VETERINARY_VISIT))).thenReturn(List.of());
        when(petLifeRecordService.create(any(UUID.class), any(UUID.class), any(CreateRequest.class)))
                .thenReturn(entryResponse("Owner notes"));

        service.appendToPetLifeRecord("public-id",
                request(false, false, false, "Monitor appetite"),
                "22222222-2222-2222-2222-222222222222");

        ArgumentCaptor<CreateRequest> captor = ArgumentCaptor.forClass(CreateRequest.class);
        verify(petLifeRecordService).create(any(UUID.class), any(UUID.class), captor.capture());
        assertTrue(captor.getValue().notes().contains("Owner notes: Monitor appetite"));
    }

    @Test
    void createsVeterinaryVisitEntry() {
        Consultation consultation = consultation("CLOSED");
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));
        when(petLifeRecordService.findByPetIdAndEventType(
                any(UUID.class), eq(PetLifeRecordEventType.VETERINARY_VISIT))).thenReturn(List.of());
        when(petLifeRecordService.create(any(UUID.class), any(UUID.class), any(CreateRequest.class)))
                .thenReturn(entryResponse("result"));

        service.appendToPetLifeRecord("public-id",
                request(false, true, false, null),
                "22222222-2222-2222-2222-222222222222");

        ArgumentCaptor<CreateRequest> captor = ArgumentCaptor.forClass(CreateRequest.class);
        verify(petLifeRecordService).create(any(UUID.class), any(UUID.class), captor.capture());
        assertEquals(PetLifeRecordEventType.VETERINARY_VISIT, captor.getValue().eventType());
    }

    @Test
    void setsConsultationMetadata() {
        Consultation consultation = consultation("ANSWERED");
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));
        when(petLifeRecordService.findByPetIdAndEventType(
                any(UUID.class), eq(PetLifeRecordEventType.VETERINARY_VISIT))).thenReturn(List.of());
        when(petLifeRecordService.create(any(UUID.class), any(UUID.class), any(CreateRequest.class)))
                .thenReturn(entryResponse("result"));

        service.appendToPetLifeRecord("public-id",
                request(true, false, false, null),
                "22222222-2222-2222-2222-222222222222");

        ArgumentCaptor<CreateRequest> captor = ArgumentCaptor.forClass(CreateRequest.class);
        verify(petLifeRecordService).create(any(UUID.class), any(UUID.class), captor.capture());
        assertEquals("CONSULTATION", captor.getValue().metadata().get("source"));
        assertEquals("public-id", captor.getValue().metadata().get("sourceReferenceId"));
    }

    @Test
    void secondCallReturnsExistingMetadataMatch() {
        Consultation consultation = consultation("ANSWERED");
        EntryResponse existing = new EntryResponse(
                UUID.randomUUID(),
                PetLifeRecordEventType.VETERINARY_VISIT,
                Instant.now(),
                "Consultation result",
                "Consultation result [public-id]",
                Map.of("source", "CONSULTATION", "sourceReferenceId", "public-id"),
                "PERSISTED",
                Instant.now(),
                Instant.now());
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));
        when(petLifeRecordService.findByPetIdAndEventType(
                any(UUID.class), eq(PetLifeRecordEventType.VETERINARY_VISIT)))
                .thenReturn(List.of(existing));

        EntryResponse result = service.appendToPetLifeRecord("public-id",
                request(true, false, false, null),
                "22222222-2222-2222-2222-222222222222");

        assertEquals(existing, result);
        verify(petLifeRecordService, never()).create(any(UUID.class), any(UUID.class), any(CreateRequest.class));
    }

    @Test
    void secondCallReturnsExistingNotesPrefixFallback() {
        Consultation consultation = consultation("ANSWERED");
        EntryResponse existing = new EntryResponse(
                UUID.randomUUID(),
                PetLifeRecordEventType.VETERINARY_VISIT,
                Instant.now(),
                "Consultation result",
                "Consultation result [public-id]\n\nAssessment: Existing",
                Map.of(),
                "PERSISTED",
                Instant.now(),
                Instant.now());
        when(consultationRepository.findByPublicId("public-id")).thenReturn(Optional.of(consultation));
        when(petLifeRecordService.findByPetIdAndEventType(
                any(UUID.class), eq(PetLifeRecordEventType.VETERINARY_VISIT)))
                .thenReturn(List.of(existing));

        EntryResponse result = service.appendToPetLifeRecord("public-id",
                request(true, false, false, null),
                "22222222-2222-2222-2222-222222222222");

        assertEquals(existing, result);
        verify(petLifeRecordService, never()).create(any(UUID.class), any(UUID.class), any(CreateRequest.class));
    }

    private Consultation consultation(String statusName) {
        ConsultationStatus status = ConsultationStatus.valueOf(statusName);
        return Consultation.builder()
                .id("consultation-id")
                .publicId("public-id")
                .petId("11111111-1111-1111-1111-111111111111")
                .ownerId("22222222-2222-2222-2222-222222222222")
                .status(status)
                .answer(ConsultationAnswer.builder()
                        .assessment("Skin irritation")
                        .recommendedActions("Use medicated shampoo")
                        .warningSigns("Contact a vet if breathing is difficult")
                        .build())
                .build();
    }

    private AppendConsultationToPetLifeRecordRequest request(
            boolean assessment,
            boolean actions,
            boolean warnings,
            String notes) {
        return AppendConsultationToPetLifeRecordRequest.builder()
                .includeAssessment(assessment)
                .includeRecommendedActions(actions)
                .includeWarningSigns(warnings)
                .notes(notes)
                .build();
    }

    private EntryResponse entryResponse(String notes) {
        return new EntryResponse(
                UUID.randomUUID(),
                PetLifeRecordEventType.VETERINARY_VISIT,
                Instant.now(),
                "Consultation result",
                notes,
                Map.of("source", "CONSULTATION", "sourceReferenceId", "public-id"),
                "PERSISTED",
                Instant.now(),
                Instant.now());
    }
}
