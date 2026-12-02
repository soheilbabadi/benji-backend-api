package social.benji.benji_backend_api.consultation.story;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationAttachment;
import social.benji.benji_backend_api.consultation.dto.ConsultationAttachmentDownloadDto;
import social.benji.benji_backend_api.consultation.dto.ConsultationAttachmentDto;
import social.benji.benji_backend_api.consultation.mapper.ConsultationAttachmentMapper;
import social.benji.benji_backend_api.consultation.repository.ConsultationAttachmentRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.consultation.security.ConsultationAuthorizationService;
import social.benji.benji_backend_api.consultation.service.impl.ConsultationAttachmentServiceImpl;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.storage.MinioProperties;
import social.benji.benji_backend_api.storage.ObjectStorage;

import java.time.Duration;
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
class Story7MinioAttachmentTest {

    @Mock private ConsultationAttachmentRepository attachmentRepository;
    @Mock private ConsultationAttachmentMapper mapper;
    @Mock private ConsultationAuthorizationService authorization;
    @Mock private ConsultationRepository consultationRepository;
    @Mock private ObjectStorage objectStorage;

    private ConsultationAttachmentServiceImpl service;
    private final MinioProperties minio = new MinioProperties(
            "http://localhost:9000", "access", "secret", "consultation-bucket", 5);

    @BeforeEach
    void setUp() {
        service = new ConsultationAttachmentServiceImpl(
                attachmentRepository, mapper, authorization, consultationRepository,
                objectStorage, minio);
    }

    @Test
    void uploadRejectsOversizedFile() {
        MultipartFile file = org.mockito.Mockito.mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(10L * 1024 * 1024 + 1);

        assertThrows(BenjiCustomException.ValidationException.class,
                () -> service.upload(UUID.randomUUID().toString(), file, UUID.randomUUID().toString()));
    }

    @Test
    void uploadRejectsUnsupportedContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "file.txt", "text/plain", "plain text".getBytes());

        assertThrows(BenjiCustomException.ValidationException.class,
                () -> service.upload(UUID.randomUUID().toString(), file, UUID.randomUUID().toString()));
    }

    @Test
    void uploadRejectsMismatchedMagicBytes() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.png", "image/png", new byte[]{1, 2, 3, 4});

        assertThrows(BenjiCustomException.ValidationException.class,
                () -> service.upload(UUID.randomUUID().toString(), file, UUID.randomUUID().toString()));
    }

    @Test
    void uploadRejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.pdf", "application/pdf", new byte[0]);

        assertThrows(BenjiCustomException.ValidationException.class,
                () -> service.upload(UUID.randomUUID().toString(), file, UUID.randomUUID().toString()));
    }

    @Test
    void uploadGeneratesKeyStoresMetadataAndCallsObjectStorage() {
        String publicId = UUID.randomUUID().toString();
        String callerId = UUID.randomUUID().toString();
        String consultationId = "consultation-mongo-id";
        Consultation consultation = Consultation.builder()
                .id(consultationId)
                .publicId(publicId)
                .build();
        byte[] pdf = "%PDF-1.7".getBytes();
        MockMultipartFile file = new MockMultipartFile(
                "file", "../report.pdf", "application/pdf", pdf);

        when(consultationRepository.findByPublicId(publicId)).thenReturn(Optional.of(consultation));
        when(authorization.requireParticipant(consultationId)).thenReturn(consultation);
        when(attachmentRepository.save(any(ConsultationAttachment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toDto(any(ConsultationAttachment.class)))
                .thenAnswer(invocation -> {
                    ConsultationAttachment attachment = invocation.getArgument(0);
                    return ConsultationAttachmentDto.builder()
                            .bucket(attachment.getBucket())
                            .storageKey(attachment.getStorageKey())
                            .build();
                });

        ConsultationAttachmentDto result = service.upload(publicId, file, callerId);

        ArgumentCaptor<ConsultationAttachment> captor =
                ArgumentCaptor.forClass(ConsultationAttachment.class);
        verify(attachmentRepository).save(captor.capture());
        ConsultationAttachment saved = captor.getValue();
        assertTrue(saved.getStorageKey().matches(
                "consultations/" + publicId + "/attachments/[0-9a-f-]+\\.pdf"));
        assertEquals("consultation-bucket", saved.getBucket());
        assertEquals("report.pdf", saved.getOriginalFilename());
        assertEquals("application/pdf", saved.getContentType());
        assertEquals(pdf.length, saved.getFileSize());
        assertEquals(saved.getStorageKey(), result.getStorageKey());

        verify(objectStorage).put(
                eq("consultation-bucket"),
                eq(saved.getStorageKey()),
                any(),
                eq((long) pdf.length),
                eq("application/pdf"));
    }

    @Test
    void uploadDeletesObjectWhenMongoSaveFails() {
        String publicId = UUID.randomUUID().toString();
        String callerId = UUID.randomUUID().toString();
        Consultation consultation = Consultation.builder()
                .id("mongo-id")
                .publicId(publicId)
                .build();
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1});

        when(consultationRepository.findByPublicId(publicId)).thenReturn(Optional.of(consultation));
        when(attachmentRepository.save(any())).thenThrow(new RuntimeException("mongo failed"));

        assertThrows(RuntimeException.class, () -> service.upload(publicId, file, callerId));

        verify(objectStorage).delete(eq("consultation-bucket"), org.mockito.ArgumentMatchers.startsWith(
                "consultations/" + publicId + "/attachments/"));
    }

    @Test
    void downloadReturnsPresignedUrlWithFiveMinuteExpiry() {
        String publicId = UUID.randomUUID().toString();
        ConsultationAttachment attachment = ConsultationAttachment.builder()
                .id("attachment-id")
                .consultationId(publicId)
                .bucket("consultation-bucket")
                .storageKey("consultations/" + publicId + "/attachments/file.pdf")
                .build();
        when(attachmentRepository.findById("attachment-id")).thenReturn(Optional.of(attachment));
        when(consultationRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(Consultation.builder().id("mongo-id").publicId(publicId).build()));
        when(objectStorage.presignedGetUrl(
                "consultation-bucket",
                attachment.getStorageKey(),
                Duration.ofSeconds(300)))
                .thenReturn("https://storage/download");

        ConsultationAttachmentDownloadDto result = service.download("attachment-id");

        assertEquals("https://storage/download", result.getUrl());
        assertEquals(300L, result.getExpiresInSeconds());
    }

    @Test
    void downloadRejectsNonParticipant() {
        String publicId = UUID.randomUUID().toString();
        ConsultationAttachment attachment = ConsultationAttachment.builder()
                .consultationId(publicId)
                .storageKey("key")
                .build();
        when(attachmentRepository.findById("attachment-id")).thenReturn(Optional.of(attachment));
        when(consultationRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(Consultation.builder().id("mongo-id").publicId(publicId).build()));
        when(authorization.requireParticipant("mongo-id"))
                .thenThrow(new BenjiCustomException.ResourceForbiddenException("Forbidden"));

        assertThrows(BenjiCustomException.ResourceForbiddenException.class,
                () -> service.download("attachment-id"));
    }

    @Test
    void downloadRejectsNullStorageKey() {
        String publicId = UUID.randomUUID().toString();
        ConsultationAttachment attachment = ConsultationAttachment.builder()
                .consultationId(publicId)
                .storageKey(null)
                .build();
        when(attachmentRepository.findById("attachment-id")).thenReturn(Optional.of(attachment));
        when(consultationRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(Consultation.builder().id("mongo-id").publicId(publicId).build()));

        assertThrows(BenjiCustomException.ResourceNotFoundException.class,
                () -> service.download("attachment-id"));
    }

    @Test
    void deleteDeletesMongoAndObjectStorage() {
        String publicId = UUID.randomUUID().toString();
        ConsultationAttachment attachment = ConsultationAttachment.builder()
                .id("attachment-id")
                .consultationId(publicId)
                .bucket("consultation-bucket")
                .storageKey("key")
                .uploadedBy("uploader")
                .build();
        when(attachmentRepository.findById("attachment-id")).thenReturn(Optional.of(attachment));
        when(consultationRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(Consultation.builder().id("mongo-id").publicId(publicId).build()));
        when(authorization.callerId()).thenReturn("uploader");

        service.deleteById("attachment-id");

        verify(attachmentRepository).deleteById("attachment-id");
        verify(objectStorage).delete("consultation-bucket", "key");
    }

    @Test
    void deleteLogsAndDoesNotThrowWhenObjectStorageDeleteFails() {
        String publicId = UUID.randomUUID().toString();
        ConsultationAttachment attachment = ConsultationAttachment.builder()
                .id("attachment-id")
                .consultationId(publicId)
                .bucket("consultation-bucket")
                .storageKey("key")
                .uploadedBy("uploader")
                .build();
        when(attachmentRepository.findById("attachment-id")).thenReturn(Optional.of(attachment));
        when(consultationRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(Consultation.builder().id("mongo-id").publicId(publicId).build()));
        when(authorization.callerId()).thenReturn("uploader");
        org.mockito.Mockito.doThrow(new RuntimeException("storage down"))
                .when(objectStorage).delete("consultation-bucket", "key");

        org.junit.jupiter.api.Assertions.assertDoesNotThrow(
                () -> service.deleteById("attachment-id"));
        verify(attachmentRepository).deleteById("attachment-id");
    }
}
