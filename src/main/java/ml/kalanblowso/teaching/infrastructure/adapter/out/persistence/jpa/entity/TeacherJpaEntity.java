package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.teaching.domain.model.Teacher;
import jakarta.persistence.*;
import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "teacher", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class TeacherJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "prenoms", nullable = false)
    private String prenoms;

    @Column(name = "email", nullable = false)
    private String email;

    public TeacherJpaEntity() {}

    public TeacherJpaEntity(UUID id, String nom, String prenoms, String email) {
        this.id = id;
        this.nom = nom;
        this.prenoms = prenoms;
        this.email = email;
    }

    public Teacher toDomaine() {
        return new Teacher(
                new TeacherId(id),
                nom, prenoms, email
        );
    }
}
