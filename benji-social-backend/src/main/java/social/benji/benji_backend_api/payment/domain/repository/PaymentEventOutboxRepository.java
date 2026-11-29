package social.benji.benji_backend_api.payment.domain.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import social.benji.benji_backend_api.payment.domain.model.PaymentEventOutbox;

import java.util.List;
import java.util.UUID;

public interface PaymentEventOutboxRepository extends JpaRepository<PaymentEventOutbox, UUID> {
    List<PaymentEventOutbox> findTop50ByProcessedFalseOrderByOccurredAtAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from PaymentEventOutbox e where e.id = :id")
    java.util.Optional<PaymentEventOutbox> findByIdForUpdate(@Param("id") UUID id);
}
