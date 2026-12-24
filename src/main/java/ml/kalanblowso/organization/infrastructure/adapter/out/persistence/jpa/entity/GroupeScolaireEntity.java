package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat GroupeScolaire.
 */
@Setter
@Getter
@Entity
@Table(name = "groupe_scolaire")
public class GroupeScolaireEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "nom_officiel", nullable = false)
    private String nomOfficiel;

    @Column(name = "nom_usuel")
    private String nomUsuel;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutGroupeScolaire statut;

    public GroupeScolaireEntity() {
        // Constructeur par defaut requis par JPA
    }

    public GroupeScolaireEntity(UUID id, String code, String nomOfficiel, String nomUsuel,
                                StatutGroupeScolaire statut) {
        this.id = id;
        this.code = code;
        this.nomOfficiel = nomOfficiel;
        this.nomUsuel = nomUsuel;
        this.statut = statut;
    }

}
