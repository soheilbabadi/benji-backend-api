package social.benji.benji_backend_api.checkin.application.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.checkin.api.dto.CreateDailyCheckInRequest;
import social.benji.benji_backend_api.checkin.api.dto.DailyCheckInResponse;
import social.benji.benji_backend_api.checkin.api.dto.UpdateDailyCheckInRequest;
import social.benji.benji_backend_api.checkin.application.DailyCheckInService;
import social.benji.benji_backend_api.checkin.domain.entity.DailyCheckIn;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.DailyCheckInRepository;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.service.PetService;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DailyCheckInServiceImpl implements DailyCheckInService {

    private final DailyCheckInRepository dailyCheckInRepository;
    private final PetService petService;

    @Override
    @Transactional
    public DailyCheckInResponse createToday(
            UUID petId,
            CreateDailyCheckInRequest request,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        if (dailyCheckInRepository.findByPetIdAndCheckInDate(petId, today).isPresent()) {
            throw new BenjiCustomException.ValidationException(
                    "A check-in already exists for today");
        }

        DailyCheckIn checkIn = new DailyCheckIn();
        checkIn.setId(UUID.randomUUID());
        checkIn.setPetId(petId);
        checkIn.setOwnerId(callerId);
        checkIn.setCheckInDate(today);
        checkIn.setAppetite(request.appetite());
        checkIn.setEnergy(request.energy());
        checkIn.setWaterIntake(request.waterIntake());
        checkIn.setNotes(request.notes());
        return toResponse(dailyCheckInRepository.save(checkIn));
    }

    @Override
    @Transactional(readOnly = true)
    public DailyCheckInResponse getToday(UUID petId, UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        DailyCheckIn checkIn = dailyCheckInRepository
                .findByPetIdAndCheckInDate(petId, today)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "No check-in found for today"));
        return toResponse(checkIn);
    }

    @Override
    @Transactional(readOnly = true)
    public DailyCheckInResponse getById(
            UUID petId,
            UUID checkInId,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        DailyCheckIn checkIn = dailyCheckInRepository.findByIdAndOwnerId(checkInId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Daily check-in not found"));
        if (!checkIn.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
        return toResponse(checkIn);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DailyCheckInResponse> list(
            UUID petId,
            UUID callerId,
            Pageable pageable) {
        petService.requireOwnedPet(petId, callerId);
        return dailyCheckInRepository
                .findByPetIdOrderByCheckInDateDesc(petId, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DailyCheckInResponse> listByDateRange(
            UUID petId,
            UUID callerId,
            LocalDate from,
            LocalDate to) {
        petService.requireOwnedPet(petId, callerId);
        if (from.isAfter(to)) {
            throw new BenjiCustomException.ValidationException("Invalid date range");
        }
        return dailyCheckInRepository
                .findByPetIdAndCheckInDateBetweenOrderByCheckInDateDesc(petId, from, to)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DailyCheckInResponse update(
            UUID petId,
            UUID checkInId,
            UpdateDailyCheckInRequest request,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        DailyCheckIn checkIn = dailyCheckInRepository.findByIdAndOwnerId(checkInId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Daily check-in not found"));
        if (!checkIn.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
        if (request.appetite() != null) {
            checkIn.setAppetite(request.appetite());
        }
        if (request.energy() != null) {
            checkIn.setEnergy(request.energy());
        }
        if (request.waterIntake() != null) {
            checkIn.setWaterIntake(request.waterIntake());
        }
        if (request.notes() != null) {
            checkIn.setNotes(request.notes().isEmpty() ? null : request.notes());
        }
        return toResponse(dailyCheckInRepository.save(checkIn));
    }

    @Override
    @Transactional
    public void delete(UUID petId, UUID checkInId, UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        DailyCheckIn checkIn = dailyCheckInRepository.findByIdAndOwnerId(checkInId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Daily check-in not found"));
        if (!checkIn.getPetId().equals(petId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
        dailyCheckInRepository.delete(checkIn);
    }

    private DailyCheckInResponse toResponse(DailyCheckIn checkIn) {
        return new DailyCheckInResponse(
                checkIn.getId(),
                checkIn.getPetId(),
                checkIn.getCheckInDate(),
                checkIn.getAppetite(),
                checkIn.getEnergy(),
                checkIn.getWaterIntake(),
                checkIn.getNotes(),
                checkIn.getCreatedAt(),
                checkIn.getUpdatedAt());
    }
}
