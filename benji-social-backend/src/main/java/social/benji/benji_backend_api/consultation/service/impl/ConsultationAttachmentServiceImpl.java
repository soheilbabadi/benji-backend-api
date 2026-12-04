package social.benji.benji_backend_api.consultation.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.dto.ConsultationAttachmentDto;
import social.benji.benji_backend_api.consultation.dto.ConsultationAttachmentDownloadDto;
import social.benji.benji_backend_api.consultation.mapper.ConsultationAttachmentMapper;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationAttachmentRepository;
import social.benji.benji_backend_api.consultation.service.ConsultationAttachmentService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.consultation.security.ConsultationAuthorizationService;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationAttachment;
import social.benji.benji_backend_api.storage.ObjectStorageProperties;
import social.benji.benji_backend_api.storage.ObjectStorage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConsultationAttachmentServiceImpl implements ConsultationAttachmentService {

    private static final long MAX_ATTACHMENT_SIZE_BYTES = 10L * 1024L * 1024L;
    private static final long DOWNLOAD_EXPIRY_SECONDS = 300L;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "application/pdf");

    private final ConsultationAttachmentRepository consultationAttachmentRepository;
    private final ConsultationAttachmentMapper consultationAttachmentMapper;
    private final ConsultationAuthorizationService authorization;
    private final ConsultationRepository consultationRepository;
    private final ObjectStorage objectStorage;
    private final ObjectStorageProperties storageProperties;

    @Override
    public ConsultationAttachmentDto upload(String consultationId, MultipartFile file, String callerId) {
        if (consultationId == null || consultationId.isBlank()) {
            throw new BenjiCustomException.ValidationException("Consultation ID is required");
        }
        if (callerId == null || callerId.isBlank()) {
            throw new BenjiCustomException.ResourceUnauthorizedException("Authentication is required");
        }
        if (file == null || file.isEmpty()) {
            throw new BenjiCustomException.ValidationException("Attachment file is required");
        }
        if (file.getSize() > MAX_ATTACHMENT_SIZE_BYTES) {
            throw new BenjiCustomException.ValidationException("Attachment file exceeds 10 MB limit");
        }

        String contentType = normalizeContentType(file.getContentType());
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BenjiCustomException.ValidationException("Unsupported attachment content type");
        }

        byte[] bytes = readBytes(file);
        if (bytes.length == 0) {
            throw new BenjiCustomException.ValidationException("Attachment file is empty");
        }
        validateMagicBytes(bytes, contentType);

        Consultation consultation = consultationRepository.findByPublicId(consultationId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Consultation not found"));
        authorization.requireParticipant(consultation.getId());

        String extension = extensionFor(contentType);
        String objectKey = "consultations/" + consultationId + "/attachments/" + UUID.randomUUID() + "." + extension;
        objectStorage.put(
                storageProperties.bucketName(),
                objectKey,
                new ByteArrayInputStream(bytes),
                bytes.length,
                contentType);

        ConsultationAttachment attachment = ConsultationAttachment.builder()
                .consultationId(consultationId)
                .originalFilename(sanitizeFilename(file.getOriginalFilename()))
                .contentType(contentType)
                .fileSize(bytes.length)
                .storageKey(objectKey)
                .bucket(storageProperties.bucketName())
                .uploadedBy(callerId)
                .createdAt(Instant.now())
                .build();
        try {
            return consultationAttachmentMapper.toDto(consultationAttachmentRepository.save(attachment));
        } catch (RuntimeException e) {
            try {
                objectStorage.delete(storageProperties.bucketName(), objectKey);
            } catch (RuntimeException cleanupFailure) {
                log.warn("Failed to cleanup orphaned consultation attachment object {}", objectKey, cleanupFailure);
            }
            throw e;
        }
    }

    @Override
    public ConsultationAttachmentDto findById(String id) {
        ConsultationAttachment attachment = consultationAttachmentRepository.findById(id)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationAttachment not found"));
        requireParticipantByPublicId(attachment.getConsultationId());
        return consultationAttachmentMapper.toDto(attachment);
    }

    @Override
    public ConsultationAttachmentDownloadDto download(String id) {
        ConsultationAttachment attachment = consultationAttachmentRepository.findById(id)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationAttachment not found"));
        requireParticipantByPublicId(attachment.getConsultationId());
        if (attachment.getStorageKey() == null || attachment.getStorageKey().isBlank()) {
            throw new BenjiCustomException.ResourceNotFoundException("Attachment storage object not found");
        }

        String bucket = attachment.getBucket();
        if (bucket == null || bucket.isBlank()) {
            bucket = storageProperties.bucketName();
        }
        String url = objectStorage.presignedGetUrl(
                bucket,
                attachment.getStorageKey(),
                Duration.ofSeconds(DOWNLOAD_EXPIRY_SECONDS));
        return ConsultationAttachmentDownloadDto.builder()
                .url(url)
                .expiresInSeconds(DOWNLOAD_EXPIRY_SECONDS)
                .build();
    }

    @Override
    public List<ConsultationAttachmentDto> findAll() {
        authorization.requireAdmin();
        return consultationAttachmentRepository.findAll().stream()
                .map(consultationAttachmentMapper::toDto)
                .toList();
    }

    @Override
    public List<ConsultationAttachmentDto> findByConsultationId(String consultationId) {
        requireParticipantByPublicId(consultationId);
        return consultationAttachmentRepository.findByConsultationId(consultationId).stream().map(consultationAttachmentMapper::toDto).toList();
    }

    @Override
    public List<ConsultationAttachmentDto> findMyUploads() {
        String callerId = authorization.callerId();
        java.util.Set<String> consultationIds = authorization.accessibleConsultations().stream()
                .map(consultation -> consultation.getPublicId() == null ? consultation.getId() : consultation.getPublicId())
                .collect(java.util.stream.Collectors.toSet());
        return consultationAttachmentRepository.findByUploadedBy(callerId).stream()
                .filter(attachment -> consultationIds.contains(attachment.getConsultationId()))
                .map(consultationAttachmentMapper::toDto)
                .toList();
    }

    @Override
    public ConsultationAttachmentDto update(ConsultationAttachmentDto attachmentDto) {
        if (attachmentDto == null || attachmentDto.getId() == null) {
            throw new BenjiCustomException.ValidationException("Attachment ID is required");
        }
        ConsultationAttachment existing = consultationAttachmentRepository.findById(attachmentDto.getId())
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationAttachment not found"));
        requireParticipantByPublicId(existing.getConsultationId());
        if (!authorization.isAdmin() && !authorization.callerId().equals(existing.getUploadedBy())) {
            throw new BenjiCustomException.ResourceForbiddenException(
                    "Only the uploader or an administrator can update this attachment");
        }
        if (attachmentDto.getOriginalFilename() != null) existing.setOriginalFilename(attachmentDto.getOriginalFilename());
        if (attachmentDto.getContentType() != null) existing.setContentType(attachmentDto.getContentType());
        existing.setFileSize(attachmentDto.getFileSize());
        return consultationAttachmentMapper.toDto(consultationAttachmentRepository.save(existing));
    }

    @Override
    public void deleteById(String id) {
        ConsultationAttachment existing = consultationAttachmentRepository.findById(id)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationAttachment not found"));
        requireParticipantByPublicId(existing.getConsultationId());
        if (!authorization.isAdmin() && !authorization.callerId().equals(existing.getUploadedBy())) {
            throw new BenjiCustomException.ResourceForbiddenException(
                    "Only the uploader or an administrator can delete this attachment");
        }
        consultationAttachmentRepository.deleteById(id);
        if (existing.getStorageKey() == null || existing.getStorageKey().isBlank()) {
            return;
        }
        String bucket = existing.getBucket();
        if (bucket == null || bucket.isBlank()) {
            bucket = storageProperties.bucketName();
        }
        try {
            objectStorage.delete(bucket, existing.getStorageKey());
        } catch (RuntimeException e) {
            log.warn("Failed to delete consultation attachment object key={} bucket={}",
                    existing.getStorageKey(), bucket, e);
        }
    }

    private void requireParticipantByPublicId(String consultationPublicId) {
        Consultation consultation = consultationRepository.findByPublicId(consultationPublicId)
                .orElseGet(() -> consultationRepository.findById(consultationPublicId).orElse(null));
        if (consultation == null) {
            throw new BenjiCustomException.ResourceNotFoundException("Consultation not found");
        }
        authorization.requireParticipant(consultation.getId());
    }

    private String normalizeContentType(String contentType) {
        return contentType == null ? "" : contentType.trim().toLowerCase(Locale.ROOT);
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new BenjiCustomException.ValidationException("Unable to read attachment file");
        }
    }

    private void validateMagicBytes(byte[] bytes, String contentType) {
        boolean valid = switch (contentType) {
            case "image/jpeg" -> bytes.length >= 3
                    && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
            case "image/png" -> bytes.length >= 8
                    && (bytes[0] & 0xFF) == 0x89
                    && bytes[1] == 'P'
                    && bytes[2] == 'N'
                    && bytes[3] == 'G';
            case "image/webp" -> bytes.length >= 12
                    && bytes[0] == 'R'
                    && bytes[1] == 'I'
                    && bytes[2] == 'F'
                    && bytes[3] == 'F'
                    && bytes[8] == 'W'
                    && bytes[9] == 'E'
                    && bytes[10] == 'B'
                    && bytes[11] == 'P';
            case "application/pdf" -> bytes.length >= 4
                    && bytes[0] == '%'
                    && bytes[1] == 'P'
                    && bytes[2] == 'D'
                    && bytes[3] == 'F';
            default -> false;
        };
        if (!valid) {
            throw new BenjiCustomException.ValidationException("Attachment content does not match declared content type");
        }
    }

    private String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "application/pdf" -> "pdf";
            default -> throw new BenjiCustomException.ValidationException("Unsupported attachment content type");
        };
    }

    private String sanitizeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "attachment";
        }
        String sanitized = originalFilename
                .replace("\\", "/");
        int slash = sanitized.lastIndexOf('/');
        if (slash >= 0) {
            sanitized = sanitized.substring(slash + 1);
        }
        sanitized = sanitized.replaceAll("[\\p{Cntrl}]+", "_").trim();
        if (sanitized.isEmpty()) {
            return "attachment";
        }
        return sanitized.length() > 255 ? sanitized.substring(0, 255) : sanitized;
    }
}
