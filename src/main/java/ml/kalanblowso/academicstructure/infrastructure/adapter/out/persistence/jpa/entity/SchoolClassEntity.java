package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour SchoolClass.
 */
@Setter
@Getter
@Entity
@Table(name = "school_class", uniqueConstraints = @UniqueConstraint(columnNames = "code_classe"))
public class SchoolClassEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "etablissement_id", columnDefinition = "UUID", nullable = false)
    private UUID etablissementId;

    @Column(name = "code_classe", nullable = false, unique = true)
    private String codeClasse;

    @Column(name = "niveau_ordre", nullable = false)
    private int niveauOrdre;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @Column(name = "annee_scolaire", nullable = false)
    private String anneeScolaire;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    public SchoolClassEntity() {
    }

    public SchoolClassEntity(UUID id, UUID etablissementId, String codeClasse, int niveauOrdre,
                             boolean actif, String anneeScolaire) {
        this(id, etablissementId, codeClasse, niveauOrdre, actif, anneeScolaire, 1);
    }

    public SchoolClassEntity(UUID id, UUID etablissementId, String codeClasse, int niveauOrdre,
                             boolean actif, String anneeScolaire, Integer capacity) {
        this.id = id;
        this.etablissementId = etablissementId;
        this.codeClasse = codeClasse;
        this.niveauOrdre = niveauOrdre;
        this.actif = actif;
        this.anneeScolaire = anneeScolaire;
        this.capacity = capacity;
    }

    public SchoolClass toDomaine() {
        return new SchoolClass(
                new SchoolClassId(id),
                etablissementId, codeClasse, niveauOrdre, actif, anneeScolaire, capacity
        );
    }
}
