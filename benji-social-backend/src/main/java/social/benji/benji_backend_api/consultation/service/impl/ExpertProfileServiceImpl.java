package social.benji.benji_backend_api.consultation.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import social.benji.benji_backend_api.consultation.domain.valueobject.ExpertVerificationStatus;
import social.benji.benji_backend_api.consultation.dto.ExpertProfileDto;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.entity.ExpertProfileEntity;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.entity.ExpertSpecialtyLookupEntity;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertProfileJpaRepository;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertSpecialtyLookupJpaRepository;
import social.benji.benji_backend_api.consultation.service.ExpertProfileService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.consultation.security.ConsultationAuthorizationService;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpertProfileServiceImpl implements ExpertProfileService {

    private final ExpertProfileJpaRepository expertProfileJpaRepository;
    private final ExpertSpecialtyLookupJpaRepository expertSpecialtyLookupJpaRepository;
    private final ConsultationAuthorizationService authorization;

    @Override
    public ExpertProfileDto create(ExpertProfileDto expertProfileDto) {
        UUID callerId = parseUuid(authorization.callerId(), "Authenticated user ID is not a valid UUID");
        if (expertProfileJpaRepository.findByUserId(callerId).isPresent()) {
            throw new BenjiCustomException.DuplicateEntityException("Expert profile already exists");
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        ExpertProfileEntity profile = ExpertProfileEntity.builder()
                .userId(callerId)
                .verificationStatus(ExpertVerificationStatus.PENDING)
                .isActive(false)
                .bio(expertProfileDto == null ? null : expertProfileDto.getBio())
                .createdAt(now)
                .updatedAt(now)
                .build();
        profile.setSpecialties(resolveSpecialties(expertProfileDto == null ? null : expertProfileDto.getSpecialties()));
        return toDto(expertProfileJpaRepository.save(profile));
    }

    @Override
    public ExpertProfileDto findById(String id) {
        UUID profileId = parseUuid(id, "Expert profile ID is not a valid UUID");
        return expertProfileJpaRepository.findById(profileId)
                .map(this::toPublicDto)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ExpertProfile not found with id: " + id));
    }

    @Override
    public List<ExpertProfileDto> findAll() {
        return expertProfileJpaRepository.findAll().stream().map(this::toPublicDto).toList();
    }

    @Override
    public ExpertProfileDto findMine() {
        UUID parsedUserId = parseUuid(authorization.callerId(), "Authenticated user ID is not a valid UUID");
        return expertProfileJpaRepository.findByUserId(parsedUserId)
                .map(this::toDto)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "ExpertProfile not found for authenticated user"));
    }

    @Override
    public List<ExpertProfileDto> findByVerificationStatus(ExpertVerificationStatus verificationStatus) {
        return expertProfileJpaRepository.findByVerificationStatus(verificationStatus).stream()
                .map(this::toPublicDto)
                .toList();
    }

    @Override
    public List<ExpertProfileDto> findAllActive() {
        return expertProfileJpaRepository.findByIsActiveTrue().stream().map(this::toPublicDto).toList();
    }

    @Override
    public List<ExpertProfileDto> findBySpecialty(String specialty) {
        return expertProfileJpaRepository.findDistinctBySpecialties_CodeIgnoreCase(specialty).stream()
                .map(this::toPublicDto)
                .toList();
    }

    @Override
    public ExpertProfileDto update(ExpertProfileDto expertProfileDto) {
        if (expertProfileDto == null || expertProfileDto.getId() == null) {
            throw new BenjiCustomException.ValidationException("Expert profile ID is required");
        }
        UUID profileId = parseUuid(expertProfileDto.getId(), "Expert profile ID is not a valid UUID");
        ExpertProfileEntity existing = expertProfileJpaRepository.findById(profileId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ExpertProfile not found"));
        if (!authorization.isAdmin() && !authorization.callerId().equals(existing.getUserId().toString())) {
            throw new BenjiCustomException.ResourceForbiddenException(
                    "Only the profile owner or an administrator can update this expert profile");
        }
        if (expertProfileDto.getBio() != null) existing.setBio(expertProfileDto.getBio());
        if (expertProfileDto.getSpecialties() != null) {
            existing.setSpecialties(resolveSpecialties(expertProfileDto.getSpecialties()));
        }
        existing.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        ExpertProfileDto dto = toDto(expertProfileJpaRepository.save(existing));
        dto.setUserId(null);
        return dto;
    }

    @Override
    public ExpertProfileDto updateAdminFields(String id, ExpertVerificationStatus verificationStatus, Boolean active) {
        UUID profileId = parseUuid(id, "Expert profile ID is not a valid UUID");
        ExpertProfileEntity existing = expertProfileJpaRepository.findById(profileId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ExpertProfile not found"));
        if (verificationStatus != null) {
            existing.setVerificationStatus(verificationStatus);
        }
        if (active != null) {
            existing.setActive(active);
        }
        existing.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        ExpertProfileDto dto = toDto(expertProfileJpaRepository.save(existing));
        dto.setUserId(null);
        return dto;
    }

    @Override
    public void deleteById(String id) {
        UUID profileId = parseUuid(id, "Expert profile ID is not a valid UUID");
        ExpertProfileEntity existing = expertProfileJpaRepository.findById(profileId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ExpertProfile not found"));
        if (!authorization.isAdmin() && !authorization.callerId().equals(existing.getUserId().toString())) {
            throw new BenjiCustomException.ResourceForbiddenException(
                    "Only the profile owner or an administrator can delete this expert profile");
        }
        expertProfileJpaRepository.deleteById(profileId);
    }

    private Set<ExpertSpecialtyLookupEntity> resolveSpecialties(Set<String> specialtyCodes) {
        if (specialtyCodes == null || specialtyCodes.isEmpty()) {
            return new LinkedHashSet<>();
        }
        Set<ExpertSpecialtyLookupEntity> resolved = new LinkedHashSet<>();
        for (String code : specialtyCodes) {
            if (code == null || code.isBlank()) {
                continue;
            }
            ExpertSpecialtyLookupEntity specialty = expertSpecialtyLookupJpaRepository.findByCodeIgnoreCase(code.trim())
                    .filter(ExpertSpecialtyLookupEntity::isActive)
                    .orElseThrow(() -> new BenjiCustomException.ValidationException(
                            "INVALID_SPECIALTY: " + code));
            resolved.add(specialty);
        }
        return resolved;
    }

    private ExpertProfileDto toPublicDto(ExpertProfileEntity profile) {
        ExpertProfileDto dto = toDto(profile);
        dto.setUserId(null);
        dto.setCreatedAt(null);
        dto.setUpdatedAt(null);
        return dto;
    }

    private ExpertProfileDto toDto(ExpertProfileEntity profile) {
        return ExpertProfileDto.builder()
                .id(profile.getId() == null ? null : profile.getId().toString())
                .userId(profile.getUserId() == null ? null : profile.getUserId().toString())
                .verificationStatus(profile.getVerificationStatus())
                .active(profile.isActive())
                .bio(profile.getBio())
                .specialties(profile.getSpecialties().stream()
                        .map(ExpertSpecialtyLookupEntity::getCode)
                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .createdAt(profile.getCreatedAt() == null ? null : profile.getCreatedAt().toInstant())
                .updatedAt(profile.getUpdatedAt() == null ? null : profile.getUpdatedAt().toInstant())
                .build();
    }

    private UUID parseUuid(String value, String message) {
        try {
            return UUID.fromString(value);
        } catch (RuntimeException ex) {
            throw new BenjiCustomException.ValidationException(message);
        }
    }
}
