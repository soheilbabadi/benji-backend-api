package social.benji.benji_backend_api.checkin.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import social.benji.benji_backend_api.checkin.domain.valueobject.AppetiteLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.EnergyLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.WaterIntakeLevel;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(
        name = "daily_check_ins",
        uniqueConstraints = @UniqueConstraint(
                name = "ux_daily_check_ins_pet_date",
                columnNames = {"pet_id", "check_in_date"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DailyCheckIn {

    @Id
    private UUID id;

    @Column(name = "pet_id", nullable = false)
    private UUID petId;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppetiteLevel appetite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnergyLevel energy;

    @Enumerated(EnumType.STRING)
    @Column(name = "water_intake", nullable = false)
    private WaterIntakeLevel waterIntake;

    @Column(length = 1000)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Version
    private long version;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
