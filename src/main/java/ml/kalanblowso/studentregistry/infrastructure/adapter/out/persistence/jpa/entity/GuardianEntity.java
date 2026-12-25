package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.studentregistry.domain.model.Guardian;

import java.util.UUID;

/**
 * Entite JPA pour le responsable legal (table guardian).
 */
@Setter
@Getter
@Entity
@Table(name = "guardian")
public class GuardianEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "prenoms", nullable = false)
    private String prenoms;

    @Column(name = "telephone")
    private String telephone;

    @Column(name = "email")
    private String email;

    @Column(name = "contact_principal", nullable = false)
    private boolean contactPrincipal;

    @Column(name = "person_ref_type")
    private String personRefType;

    @Column(name = "person_ref_id", columnDefinition = "UUID")
    private UUID personRefId;

    public GuardianEntity() {
    }

    public GuardianEntity(UUID id, String nom, String prenoms, String telephone, String email, boolean contactPrincipal,
                          String personRefType, UUID personRefId) {
        this.id = id;
        this.nom = nom;
        this.prenoms = prenoms;
        this.telephone = telephone;
        this.email = email;
        this.contactPrincipal = contactPrincipal;
        this.personRefType = personRefType;
        this.personRefId = personRefId;
    }

    public static GuardianEntity fromDomaine(Guardian guardian) {
        return new GuardianEntity(
                guardian.id(),
                guardian.nom(),
                guardian.prenoms(),
                guardian.telephone(),
                guardian.email(),
                guardian.contactPrincipal(),
                guardian.personRefType(),
                guardian.personRefId()
        );
    }

    public Guardian toDomaine() {
        return new Guardian(id, nom, prenoms, telephone, email, contactPrincipal, personRefType, personRefId);
    }
}
