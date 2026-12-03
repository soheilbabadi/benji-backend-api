package social.benji.benji_backend_api.checkin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import social.benji.benji_backend_api.checkin.api.dto.CreateDailyCheckInRequest;
import social.benji.benji_backend_api.checkin.api.dto.DailyCheckInResponse;
import social.benji.benji_backend_api.checkin.api.dto.UpdateDailyCheckInRequest;
import social.benji.benji_backend_api.checkin.application.impl.DailyCheckInServiceImpl;
import social.benji.benji_backend_api.checkin.domain.entity.DailyCheckIn;
import social.benji.benji_backend_api.checkin.domain.valueobject.AppetiteLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.EnergyLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.WaterIntakeLevel;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.DailyCheckInRepository;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.service.PetService;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DailyCheckInServiceTest {
    private DailyCheckInRepository repository;
    private PetService petService;
    private DailyCheckInServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(DailyCheckInRepository.class);
        petService = mock(PetService.class);
        service = new DailyCheckInServiceImpl(repository, petService);
    }

    @Test
    void createTodayCreatesOwnedCheckInAndReturnsIt() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        CreateDailyCheckInRequest request = new CreateDailyCheckInRequest(
                AppetiteLevel.GOOD, EnergyLevel.NORMAL, WaterIntakeLevel.NORMAL, "Eating normally");
        when(repository.findByPetIdAndCheckInDate(eq(petId), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(repository.save(any(DailyCheckIn.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DailyCheckInResponse response = service.createToday(petId, request, ownerId);

        assertThat(response.petId()).isEqualTo(petId);
        assertThat(response.appetite()).isEqualTo(AppetiteLevel.GOOD);
        assertThat(response.checkInDate()).isEqualTo(LocalDate.now(ZoneOffset.UTC));
        verify(petService).requireOwnedPet(petId, ownerId);
        verify(repository).save(any(DailyCheckIn.class));
    }

    @Test
    void createTodayRejectsDuplicateUtcDate() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        when(repository.findByPetIdAndCheckInDate(eq(petId), any(LocalDate.class)))
                .thenReturn(Optional.of(checkIn(petId, ownerId)));

        assertThatThrownBy(() -> service.createToday(petId,
                new CreateDailyCheckInRequest(AppetiteLevel.GOOD, EnergyLevel.GOOD,
                        WaterIntakeLevel.NORMAL, null), ownerId))
                .isInstanceOf(BenjiCustomException.ValidationException.class)
                .hasMessageContaining("A check-in already exists for today");
        verify(repository, never()).save(any());
    }

    @Test
    void getTodayFindsUtcCheckInAndGetByIdEnforcesPet() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        DailyCheckIn checkIn = checkIn(petId, ownerId);
        when(repository.findByPetIdAndCheckInDate(eq(petId), any(LocalDate.class)))
                .thenReturn(Optional.of(checkIn));
        when(repository.findByIdAndOwnerId(checkIn.getId(), ownerId))
                .thenReturn(Optional.of(checkIn));

        assertThat(service.getToday(petId, ownerId).id()).isEqualTo(checkIn.getId());
        assertThat(service.getById(petId, checkIn.getId(), ownerId).petId()).isEqualTo(petId);

        DailyCheckIn wrongPet = checkIn(UUID.randomUUID(), ownerId);
        wrongPet.setId(checkIn.getId());
        when(repository.findByIdAndOwnerId(checkIn.getId(), ownerId)).thenReturn(Optional.of(wrongPet));
        assertThatThrownBy(() -> service.getById(petId, checkIn.getId(), ownerId))
                .isInstanceOf(BenjiCustomException.ResourceForbiddenException.class);
    }

    @Test
    void listAndDateRangeReturnResponses() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        DailyCheckIn checkIn = checkIn(petId, ownerId);
        PageRequest pageable = PageRequest.of(0, 10);
        when(repository.findByPetIdOrderByCheckInDateDesc(petId, pageable))
                .thenReturn(new PageImpl<>(List.of(checkIn)));
        LocalDate from = LocalDate.now(ZoneOffset.UTC).minusDays(7);
        LocalDate to = LocalDate.now(ZoneOffset.UTC);
        when(repository.findByPetIdAndCheckInDateBetweenOrderByCheckInDateDesc(petId, from, to))
                .thenReturn(List.of(checkIn));

        Page<DailyCheckInResponse> page = service.list(petId, ownerId, pageable);
        List<DailyCheckInResponse> range = service.listByDateRange(petId, ownerId, from, to);

        assertThat(page.getContent()).hasSize(1);
        assertThat(range).hasSize(1);
    }

    @Test
    void dateRangeRejectsFromAfterTo() {
        UUID petId = UUID.randomUUID();
        LocalDate now = LocalDate.now(ZoneOffset.UTC);
        assertThatThrownBy(() -> service.listByDateRange(petId, UUID.randomUUID(), now, now.minusDays(1)))
                .isInstanceOf(BenjiCustomException.ValidationException.class);
        verify(repository, never()).findByPetIdAndCheckInDateBetweenOrderByCheckInDateDesc(any(), any(), any());
    }

    @Test
    void updatePartiallyUpdatesAndEmptyNotesClearsToNull() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        DailyCheckIn checkIn = checkIn(petId, ownerId);
        when(repository.findByIdAndOwnerId(checkIn.getId(), ownerId)).thenReturn(Optional.of(checkIn));
        when(repository.save(checkIn)).thenReturn(checkIn);

        DailyCheckInResponse response = service.update(petId, checkIn.getId(),
                new UpdateDailyCheckInRequest(AppetiteLevel.LOW, null, null, ""), ownerId);

        assertThat(response.appetite()).isEqualTo(AppetiteLevel.LOW);
        assertThat(checkIn.getNotes()).isNull();
        verify(repository).save(checkIn);
    }

    @Test
    void deleteHardDeletesOnlyDailyCheckIn() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        DailyCheckIn checkIn = checkIn(petId, ownerId);
        when(repository.findByIdAndOwnerId(checkIn.getId(), ownerId)).thenReturn(Optional.of(checkIn));

        service.delete(petId, checkIn.getId(), ownerId);

        verify(repository).findByIdAndOwnerId(checkIn.getId(), ownerId);
        verify(repository).delete(checkIn);
        verifyNoMoreInteractions(repository);
    }

    private DailyCheckIn checkIn(UUID petId, UUID ownerId) {
        DailyCheckIn checkIn = new DailyCheckIn();
        checkIn.setId(UUID.randomUUID());
        checkIn.setPetId(petId);
        checkIn.setOwnerId(ownerId);
        checkIn.setCheckInDate(LocalDate.now(ZoneOffset.UTC));
        checkIn.setAppetite(AppetiteLevel.NORMAL);
        checkIn.setEnergy(EnergyLevel.NORMAL);
        checkIn.setWaterIntake(WaterIntakeLevel.NORMAL);
        checkIn.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        checkIn.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return checkIn;
    }
}
