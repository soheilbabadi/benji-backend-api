package social.benji.benji_backend_api.consultation.story;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.model.ExpertProfile;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.domain.valueobject.ExpertVerificationStatus;
import social.benji.benji_backend_api.consultation.infrastructure.migration.ConsultationAssignedExpertBackfillRunner;
import social.benji.benji_backend_api.consultation.infrastructure.migration.ExpertProfileMigrationRunner;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.entity.ExpertProfileEntity;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.entity.ExpertSpecialtyLookupEntity;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertProfileJpaRepository;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertSpecialtyLookupJpaRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.consultation.repository.ExpertProfileRepository;
import social.benji.benji_backend_api.consultation.security.ConsultationAuthorizationService;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Story2b2cMigrationRunnerTest {

    @Mock
    private ExpertProfileRepository expertProfileRepository;
    @Mock
    private ExpertProfileJpaRepository expertProfileJpaRepository;
    @Mock
    private ExpertSpecialtyLookupJpaRepository expertSpecialtyLookupJpaRepository;
    @Mock
    private ConsultationRepository consultationRepository;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void expertProfileMigrationCopiesToPostgresAndIsIdempotentWithUnresolvedSpecialtiesIgnored() {
        UUID userId = UUID.randomUUID();
        ExpertProfile source = ExpertProfile.builder()
                .id("mongo-profile-1")
                .userId(userId.toString())
                .verificationStatus(ExpertVerificationStatus.PENDING)
                .isActive(true)
                .bio("bio")
                .specialties(Set.of("DOG", "UNKNOWN"))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        ExpertSpecialtyLookupEntity dog = ExpertSpecialtyLookupEntity.builder()
                .id(UUID.randomUUID())
                .code("DOG")
                .isActive(true)
                .labelFa("سگ")
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();

        when(expertProfileRepository.findAll()).thenReturn(List.of(source), List.of(source));
        when(expertProfileJpaRepository.existsByUserId(userId)).thenReturn(false, true);
        when(expertSpecialtyLookupJpaRepository.findByCodeIgnoreCase("DOG")).thenReturn(Optional.of(dog));
        when(expertSpecialtyLookupJpaRepository.findByCodeIgnoreCase("UNKNOWN")).thenReturn(Optional.empty());

        ExpertProfileMigrationRunner runner = new ExpertProfileMigrationRunner(
                expertProfileRepository,
                expertProfileJpaRepository,
                expertSpecialtyLookupJpaRepository);

        assertDoesNotThrow(() -> runner.run(new DefaultApplicationArguments(new String[0])));
        assertDoesNotThrow(() -> runner.run(new DefaultApplicationArguments(new String[0])));

        ArgumentCaptor<ExpertProfileEntity> captor = ArgumentCaptor.forClass(ExpertProfileEntity.class);
        verify(expertProfileJpaRepository, times(1)).save(captor.capture());
        ExpertProfileEntity migrated = captor.getValue();
        assertEquals(userId, migrated.getUserId());
        assertEquals(1, migrated.getSpecialties().size());
        assertEquals("DOG", migrated.getSpecialties().iterator().next().getCode());
    }

    @Test
    void assignedExpertBackfillConvertsOldUserIdToExpertProfileId() {
        UUID oldUserId = UUID.randomUUID();
        UUID expertProfileId = UUID.randomUUID();
        Consultation consultation = Consultation.builder()
                .id("consultation-1")
                .publicId(UUID.randomUUID().toString())
                .ownerId(UUID.randomUUID().toString())
                .status(ConsultationStatus.SUBMITTED)
                .assignedExpertId(oldUserId.toString())
                .build();
        ExpertProfileEntity expertProfile = ExpertProfileEntity.builder()
                .id(expertProfileId)
                .userId(oldUserId)
                .verificationStatus(ExpertVerificationStatus.VERIFIED)
                .isActive(true)
                .build();

        when(consultationRepository.findAll()).thenReturn(List.of(consultation));
        when(expertProfileJpaRepository.findByUserId(oldUserId)).thenReturn(Optional.of(expertProfile));

        ConsultationAssignedExpertBackfillRunner runner = new ConsultationAssignedExpertBackfillRunner(
                consultationRepository, expertProfileJpaRepository);
        runner.run(new DefaultApplicationArguments(new String[0]));

        ArgumentCaptor<Consultation> captor = ArgumentCaptor.forClass(Consultation.class);
        verify(consultationRepository).save(captor.capture());
        assertEquals(expertProfileId.toString(), captor.getValue().getAssignedExpertId());
    }

    @Test
    void authorizationAllowsAssignedExpertUsingExpertProfileIdSemantic() {
        UUID expertProfileId = UUID.randomUUID();
        UUID expertUserId = UUID.randomUUID();
        Consultation consultation = Consultation.builder()
                .id("consultation-1")
                .ownerId(UUID.randomUUID().toString())
                .assignedExpertId(expertProfileId.toString())
                .status(ConsultationStatus.UNDER_REVIEW)
                .build();
        ExpertProfileEntity expertProfile = ExpertProfileEntity.builder()
                .id(expertProfileId)
                .userId(expertUserId)
                .verificationStatus(ExpertVerificationStatus.VERIFIED)
                .isActive(true)
                .build();

        when(consultationRepository.findById("consultation-1")).thenReturn(Optional.of(consultation));
        when(expertProfileJpaRepository.findById(expertProfileId)).thenReturn(Optional.of(expertProfile));

        UserPrincipal principal = new UserPrincipal(expertUserId, "+98***0000", List.of());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.authorities()));

        ConsultationAuthorizationService service = new ConsultationAuthorizationService(
                consultationRepository, expertProfileJpaRepository);
        assertEquals(consultation, service.requireAssignedExpert("consultation-1"));
    }
}
