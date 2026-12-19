package social.benji.benji_backend_api.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@RevisionEntity(BenjiRevisionListener.class)
@Table(name = "benji_revinfo")
@Getter
@Setter
public class BenjiRevisionEntity {
    @Id
    @GeneratedValue
    @RevisionNumber
    @Column(name = "revision_id")
    private int revisionId;

    @RevisionTimestamp
    @Column(name = "revision_timestamp", nullable = false)
    private Instant revisionTimestamp;

    @Column(name = "actor_user_id")
    private UUID actorUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_type", nullable = false, length = 20)
    private BenjiActorType actorType = BenjiActorType.SYSTEM;

    @Column(name = "correlation_id", length = 128)
    private String correlationId;
}
