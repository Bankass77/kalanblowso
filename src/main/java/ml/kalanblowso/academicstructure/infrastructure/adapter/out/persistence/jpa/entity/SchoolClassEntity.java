package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour SchoolClass.
 */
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

    public SchoolClassEntity() {
    }

    public SchoolClassEntity(UUID id, UUID etablissementId, String codeClasse, int niveauOrdre,
                             boolean actif, String anneeScolaire) {
        this.id = id;
        this.etablissementId = etablissementId;
        this.codeClasse = codeClasse;
        this.niveauOrdre = niveauOrdre;
        this.actif = actif;
        this.anneeScolaire = anneeScolaire;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEtablissementId() { return etablissementId; }
    public void setEtablissementId(UUID etablissementId) { this.etablissementId = etablissementId; }
    public String getCodeClasse() { return codeClasse; }
    public void setCodeClasse(String codeClasse) { this.codeClasse = codeClasse; }
    public int getNiveauOrdre() { return niveauOrdre; }
    public void setNiveauOrdre(int niveauOrdre) { this.niveauOrdre = niveauOrdre; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public String getAnneeScolaire() { return anneeScolaire; }
    public void setAnneeScolaire(String anneeScolaire) { this.anneeScolaire = anneeScolaire; }

    public SchoolClass toDomaine() {
        return new SchoolClass(
                new ml.kalanblowso.academicstructure.domain.vo.SchoolClassId(id),
                etablissementId, codeClasse, niveauOrdre, actif, anneeScolaire
        );
    }
}
