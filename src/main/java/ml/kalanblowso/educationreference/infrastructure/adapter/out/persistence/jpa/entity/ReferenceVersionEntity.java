package ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.educationreference.domain.model.ReferenceVersion;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA pour ReferenceVersion.
 */
@Setter
@Getter
@Entity
@Table(name = "reference_version", uniqueConstraints = @UniqueConstraint(columnNames = "version"))
public class ReferenceVersionEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "version", nullable = false, unique = true)
    private String version;

    @Column(name = "publiee", nullable = false)
    private boolean publiee;

    @Column(name = "date_publication")
    private Instant datePublication;

    public ReferenceVersionEntity() {
    }

    public ReferenceVersionEntity(UUID id, String version, boolean publiee, Instant datePublication) {
        this.id = id;
        this.version = version;
        this.publiee = publiee;
        this.datePublication = datePublication;
    }

    public ReferenceVersion toDomaine() {
        return new ReferenceVersion(
                new ReferenceId(id),
                version, publiee, datePublication
        );
    }
}
