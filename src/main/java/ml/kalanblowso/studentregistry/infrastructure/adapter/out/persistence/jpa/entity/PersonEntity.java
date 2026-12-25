package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * Entite JPA pour Person.
 */
@Setter
@Getter
@Entity
@Table(name = "person")
public class PersonEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "prenoms", nullable = false)
    private String prenoms;

    public PersonEntity() {
    }

    public PersonEntity(UUID id, String nom, String prenoms) {
        this.id = id;
        this.nom = nom;
        this.prenoms = prenoms;
    }

}
