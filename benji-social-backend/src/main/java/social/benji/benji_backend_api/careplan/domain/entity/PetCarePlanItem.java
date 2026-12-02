package social.benji.benji_backend_api.careplan.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "pet_care_plan_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PetCarePlanItem {

    @Id
    private UUID id;

    @Column(name = "pet_care_plan_id", nullable = false)
    private UUID petCarePlanId;

    @Column(name = "care_plan_item_id", nullable = false)
    private UUID carePlanItemId;

    @Column(name = "reminder_id", nullable = false)
    private UUID reminderId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }
}
