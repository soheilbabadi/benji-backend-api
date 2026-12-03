package social.benji.benji_backend_api.checkin.infrastructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.checkin.domain.entity.DailyCheckIn;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DailyCheckInRepository extends JpaRepository<DailyCheckIn, UUID> {

    Optional<DailyCheckIn> findByPetIdAndCheckInDate(UUID petId, LocalDate checkInDate);

    Page<DailyCheckIn> findByPetIdOrderByCheckInDateDesc(UUID petId, Pageable pageable);

    List<DailyCheckIn> findByPetIdAndCheckInDateBetweenOrderByCheckInDateDesc(
            UUID petId,
            LocalDate from,
            LocalDate to
    );

    Optional<DailyCheckIn> findByIdAndOwnerId(UUID id, UUID ownerId);
}
