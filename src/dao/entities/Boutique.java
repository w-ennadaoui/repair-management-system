package dao.entities;

import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Boutique de réparation. Lombok génère les getters, les setters et le constructeur vide. */
@Entity
@Table(name = "boutiques")
@Getter
@Setter
@NoArgsConstructor
public class Boutique {

    /** Long et non long : null signifie « pas encore enregistrée ». */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 30)
    private String patente;

    @Column(nullable = false)
    private String adresse;

    @Column(nullable = false, length = 80)
    private String ville;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Column(nullable = false, length = 150)
    private String email;

    /** Longueur maximale d'une colonne TEXT de MySQL. */
    @Column(length = 65535)
    private String description;

    /** Remplie par Hibernate à l'insertion, jamais modifiée ensuite. */
    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDate dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutBoutique statut;

    /** Temporaire : deviendra un @ManyToOne vers l'entité Proprietaire de Mehdi. */
    @Column(name = "proprietaire_id", nullable = false, updatable = false)
    private Long proprietaireId;

    public boolean estActive() {
        return statut == StatutBoutique.ACTIVE;
    }
}
