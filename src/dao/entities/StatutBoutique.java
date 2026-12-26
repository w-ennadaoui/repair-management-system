package dao.entities;

/** États possibles d'une boutique. */
public enum StatutBoutique {

    ACTIVE("Active"),
    INACTIVE("Inactive");

    private final String libelle;

    StatutBoutique(String libelle) {
        this.libelle = libelle;
    }

    /** Texte affiché dans les écrans. En base, on enregistre name(). */
    @Override
    public String toString() {
        return libelle;
    }
}
