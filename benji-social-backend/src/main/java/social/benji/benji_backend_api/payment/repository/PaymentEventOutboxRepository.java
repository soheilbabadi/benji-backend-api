package social.benji.benji_backend_api.payment.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import social.benji.benji_backend_api.payment.domain.PaymentEventOutboxEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentEventOutboxRepository extends JpaRepository<PaymentEventOutboxEntity, UUID> {

    /** Relay polling query (idx_outbox_processed_occurred). */
    List<PaymentEventOutboxEntity> findAllByProcessedFalseOrderByOccurredAtAsc(Pageable pageable);

    boolean existsByAggregateIdAndEventType(UUID aggregateId,
                                            social.benji.benji_backend_api.payment.domain.PaymentEventType type);

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from PaymentEventOutboxEntity e where e.id = :id")
    Optional<PaymentEventOutboxEntity> findByIdForUpdate(@Param("id") UUID id);
}
