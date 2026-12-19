package social.benji.benji_backend_api.consultation.infrastructure.migration;

import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.service.ConsultationLifecycleService;

@Component
public class ConsultationPublicIdBeforeConvertCallback implements BeforeConvertCallback<Consultation> {

    private final ConsultationLifecycleService consultationLifecycleService;

    public ConsultationPublicIdBeforeConvertCallback(ConsultationLifecycleService consultationLifecycleService) {
        this.consultationLifecycleService = consultationLifecycleService;
    }

    @Override
    public Consultation onBeforeConvert(Consultation consultation, String collectionName) {
        consultationLifecycleService.assignPublicIdIfMissing(consultation);
        return consultation;
    }
}
