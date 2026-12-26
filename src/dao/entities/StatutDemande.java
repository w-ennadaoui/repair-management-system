package dao.entities;

/** États possibles d'une demande d'intégration. */
public enum StatutDemande {

    EN_ATTENTE("En attente"),
    ACCEPTEE("Acceptée"),
    REFUSEE("Refusée");

    private final String libelle;

    StatutDemande(String libelle) {
        this.libelle = libelle;
    }

    /** Texte affiché dans les écrans. En base, on enregistre name(). */
    @Override
    public String toString() {
        return libelle;
    }
}
