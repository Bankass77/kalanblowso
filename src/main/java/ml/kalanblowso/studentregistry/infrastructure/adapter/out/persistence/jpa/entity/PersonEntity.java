package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour Person.
 */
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

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenoms() { return prenoms; }
    public void setPrenoms(String prenoms) { this.prenoms = prenoms; }
}
