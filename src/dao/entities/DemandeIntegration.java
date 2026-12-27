package dao.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Demande envoyée par un réparateur sans boutique à une boutique existante. */
@Entity
@Table(name = "demandes_integration")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class DemandeIntegration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false, length = 80)
    private String nomCandidat;

    @Column(name = "prenom", nullable = false, length = 80)
    private String prenomCandidat;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Column(nullable = false, length = 120)
    private String specialite;

    @Column(name = "experience_annees", nullable = false)
    private int anneesExperience;

    @Column(name = "message_motivation", nullable = false, length = 65535)
    private String message;

    @Column(name = "date_demande", nullable = false, updatable = false)
    private LocalDateTime dateDemande;

    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDemande statut;

    @Column(name = "motif_refus", length = 500)
    private String motifRefus;

    /** Plusieurs demandes concernent une même boutique. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, updatable = false)
    private Boutique boutique;

    public DemandeIntegration(String nomCandidat, String prenomCandidat, String email, String telephone,
            String specialite, int anneesExperience, String message) {
        this.nomCandidat = nomCandidat;
        this.prenomCandidat = prenomCandidat;
        this.email = email;
        this.telephone = telephone;
        this.specialite = specialite;
        this.anneesExperience = anneesExperience;
        this.message = message;
    }

    public String getNomComplet() {
        return prenomCandidat + " " + nomCandidat;
    }
}
