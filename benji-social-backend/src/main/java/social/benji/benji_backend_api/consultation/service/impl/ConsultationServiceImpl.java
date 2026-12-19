package social.benji.benji_backend_api.consultation.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.dto.AppendConsultationToPetLifeRecordRequest;
import social.benji.benji_backend_api.consultation.dto.ConsultationDto;
import social.benji.benji_backend_api.consultation.mapper.ConsultationMapper;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationAnswer;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.consultation.service.ConsultationLifecycleService;
import social.benji.benji_backend_api.consultation.service.ConsultationService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.consultation.security.ConsultationAuthorizationService;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertProfileJpaRepository;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.CreateRequest;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.EntryResponse;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationMapper consultationMapper;
    private final ConsultationAuthorizationService authorization;
    private final PetService petService;
    private final ExpertProfileJpaRepository expertProfileJpaRepository;
    private final PetLifeRecordService petLifeRecordService;
    private final ConsultationLifecycleService consultationLifecycleService;

    @Override
    public ConsultationDto create(ConsultationDto consultationDto) {
        if (consultationDto == null) {
            throw new BenjiCustomException.ValidationException("Consultation request is required");
        }
        String callerId = authorization.callerId();
        requireOwnedPet(consultationDto.getPetId(), callerId);
        Consultation consultation = consultationMapper.toModel(consultationDto);
        consultation.setOwnerId(callerId);
        consultation.setAssignedExpertId(null);
        consultation.setStatus(ConsultationStatus.DRAFT);
        consultation.setPrice(null);
        java.time.Instant now = java.time.Instant.now();
        consultation.setCreatedAt(now);
        consultation.setUpdatedAt(now);
        consultation.setClosedAt(null);
        consultation.setAnsweredAt(null);
        consultation.setAnswer(null);
        consultation.setAttachmentIds(null);
        consultation.setSharedPetDataTypes(null);
        consultationLifecycleService.assignPublicIdIfMissing(consultation);
        return consultationMapper.toDto(consultationRepository.save(consultation));
    }

    @Override
    public ConsultationDto findById(String id) {
        return consultationMapper.toDto(authorization.requireParticipant(id));
    }

    @Override
    public List<ConsultationDto> findAll() {
        return authorization.accessibleConsultations().stream()
                .map(consultationMapper::toDto)
                .toList();
    }

    @Override
    public List<ConsultationDto> findMyOwnerConsultations() {
        return consultationRepository.findByOwnerId(authorization.callerId()).stream()
                .map(consultationMapper::toDto)
                .toList();
    }

    @Override
    public List<ConsultationDto> findMyAssignedExpertConsultations() {
        final UUID expertUserId;
        try {
            expertUserId = UUID.fromString(authorization.callerId());
        } catch (IllegalArgumentException ex) {
            throw new BenjiCustomException.ResourceForbiddenException("Authenticated user ID is not a valid UUID");
        }
        List<Consultation> consultations = expertProfileJpaRepository.findByUserId(expertUserId)
                .map(profile -> consultationRepository.findByAssignedExpertId(profile.getId().toString()))
                .orElse(List.of());
        return consultations.stream()
                .map(consultationMapper::toDto)
                .toList();
    }

    @Override
    public List<ConsultationDto> findByStatus(ConsultationStatus status) {
        return authorization.accessibleConsultations().stream()
                .filter(consultation -> status == consultation.getStatus())
                .map(consultationMapper::toDto)
                .toList();
    }

    @Override
    public ConsultationDto update(ConsultationDto consultationDto) {
        authorization.requireAdmin();
        if (consultationDto == null || consultationDto.getId() == null) {
            throw new BenjiCustomException.ValidationException("Consultation ID is required");
        }
        Consultation existing = authorization.requireConsultation(consultationDto.getId());
        if (consultationDto.getPetId() != null) {
            requireOwnedPet(consultationDto.getPetId(), existing.getOwnerId());
            existing.setPetId(consultationDto.getPetId());
        }
        if (consultationDto.getCategory() != null) existing.setCategory(consultationDto.getCategory());
        if (consultationDto.getSubject() != null) existing.setSubject(consultationDto.getSubject());
        if (consultationDto.getQuestion() != null) existing.setQuestion(consultationDto.getQuestion());
        if (consultationDto.getPrice() != null) existing.setPrice(consultationDto.getPrice());
        existing.setEmergencyDisclaimerAccepted(consultationDto.isEmergencyDisclaimerAccepted());
        existing.setUpdatedAt(java.time.Instant.now());
        return consultationMapper.toDto(consultationRepository.save(existing));
    }

    @Override
    public EntryResponse appendToPetLifeRecord(
            String consultationPublicId,
            AppendConsultationToPetLifeRecordRequest request,
            String callerId) {
        if (consultationPublicId == null || consultationPublicId.isBlank()) {
            throw new BenjiCustomException.ResourceNotFoundException("Consultation not found");
        }
        Consultation consultation = consultationRepository.findByPublicId(consultationPublicId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Consultation not found"));
        authorization.requireOwner(consultation.getId());

        if (consultation.getStatus() != ConsultationStatus.ANSWERED
                && consultation.getStatus() != ConsultationStatus.CLOSED) {
            throw new BenjiCustomException.ValidationException("Consultation is not answered yet");
        }
        if (consultation.getPetId() == null || consultation.getPetId().isBlank()) {
            throw new BenjiCustomException.ValidationException("Consultation is not linked to a pet");
        }
        if (request == null
                || (!request.isIncludeAssessment()
                && !request.isIncludeRecommendedActions()
                && !request.isIncludeWarningSigns()
                && (request.getNotes() == null || request.getNotes().isBlank()))) {
            throw new BenjiCustomException.ValidationException(
                    "At least one section or notes must be selected");
        }

        // ConsultationAnswer is embedded in Consultation when the expert answer is submitted.
        ConsultationAnswer answer = consultation.getAnswer();
        if (answer == null) {
            throw new BenjiCustomException.ValidationException("Consultation has no answer yet");
        }

        List<String> sections = new ArrayList<>();
        if (request.isIncludeAssessment() && hasText(answer.getAssessment())) {
            sections.add("Assessment: " + answer.getAssessment().strip());
        }
        if (request.isIncludeRecommendedActions() && hasText(answer.getRecommendedActions())) {
            sections.add("Recommended actions: " + answer.getRecommendedActions().strip());
        }
        if (request.isIncludeWarningSigns() && hasText(answer.getWarningSigns())) {
            sections.add("Warning signs: " + answer.getWarningSigns().strip());
        }
        if (request.getNotes() != null && !request.getNotes().isBlank()) {
            sections.add("Owner notes: " + request.getNotes().strip());
        }
        if (sections.isEmpty()) {
            throw new BenjiCustomException.ValidationException(
                    "At least one section or notes must be selected");
        }

        UUID petId;
        UUID actorId;
        try {
            petId = UUID.fromString(consultation.getPetId());
            actorId = UUID.fromString(callerId);
        } catch (IllegalArgumentException e) {
            throw new BenjiCustomException.ValidationException("Pet ID and owner ID must be valid UUIDs");
        }

        String descriptionPrefix = "Consultation result [" + consultationPublicId + "]";
        String combinedText = descriptionPrefix + "\n\n" + String.join("\n\n", sections);
        Map<String, Object> metadata = Map.of(
                "source", "CONSULTATION",
                "sourceReferenceId", consultationPublicId);

        for (EntryResponse existing : petLifeRecordService.findByPetIdAndEventType(
                petId,
                PetLifeRecordEventType.VETERINARY_VISIT)) {
            boolean matchingReference = existing.metadata() != null
                    && consultationPublicId.equals(existing.metadata().get("sourceReferenceId"));
            boolean matchingPrefix = existing.notes() != null
                    && existing.notes().startsWith(descriptionPrefix);
            if (matchingReference || matchingPrefix) {
                return existing;
            }
        }

        return petLifeRecordService.create(
                petId,
                actorId,
                new CreateRequest(
                        PetLifeRecordEventType.VETERINARY_VISIT,
                        Instant.now(),
                        "Consultation result",
                        combinedText,
                        metadata));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    @Override
    public void deleteById(String id) {
        authorization.requireAdmin();
        if (!consultationRepository.existsById(id)) {
            throw new BenjiCustomException.ResourceNotFoundException("Consultation not found with id: " + id);
        }
        consultationRepository.deleteById(id);
    }

    private void requireOwnedPet(String petId, String ownerId) {
        if (petId == null) {
            return;
        }
        try {
            petService.requireOwnedPet(UUID.fromString(petId), UUID.fromString(ownerId));
        } catch (IllegalArgumentException e) {
            throw new BenjiCustomException.ValidationException("Pet ID and owner ID must be valid UUIDs");
        }
    }
}
