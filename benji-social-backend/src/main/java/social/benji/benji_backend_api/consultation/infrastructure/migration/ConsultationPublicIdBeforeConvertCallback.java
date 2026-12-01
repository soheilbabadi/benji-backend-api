package social.benji.benji_backend_api.consultation.infrastructure.migration;

import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;

import java.util.UUID;

@Component
public class ConsultationPublicIdBeforeConvertCallback implements BeforeConvertCallback<Consultation> {

    @Override
    public Consultation onBeforeConvert(Consultation consultation, String collectionName) {
        if (!consultation.hasPublicId()) {
            consultation.setPublicId(UUID.randomUUID().toString());
        }
        return consultation;
    }
}
