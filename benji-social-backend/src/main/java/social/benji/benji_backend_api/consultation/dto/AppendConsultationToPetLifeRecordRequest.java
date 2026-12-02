package social.benji.benji_backend_api.consultation.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppendConsultationToPetLifeRecordRequest {
    private boolean includeAssessment;
    private boolean includeRecommendedActions;
    private boolean includeWarningSigns;

    @Size(max = 1000)
    private String notes;
}
