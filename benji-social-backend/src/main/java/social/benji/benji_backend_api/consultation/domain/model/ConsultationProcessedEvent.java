package social.benji.benji_backend_api.consultation.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "consultation_processed_events")
@CompoundIndex(name = "ux_consultation_event", def = "{'consultationPublicId': 1, 'eventId': 1}", unique = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationProcessedEvent {

    @Id
    private String id;
    private String consultationPublicId;
    private String eventId;
    private Instant processedAt;
    private String eventType;
}
