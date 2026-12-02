package social.benji.benji_backend_api.consultation.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationProcessedEvent;

import java.util.Optional;

public interface ConsultationProcessedEventRepository extends MongoRepository<ConsultationProcessedEvent, String> {

    boolean existsByConsultationPublicIdAndEventId(String consultationPublicId, String eventId);

    Optional<ConsultationProcessedEvent> findByConsultationPublicIdAndEventId(String consultationPublicId, String eventId);
}
