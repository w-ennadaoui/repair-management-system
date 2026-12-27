package presentation;

import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

import dao.entities.Boutique;
import dao.entities.StatutBoutique;
import service.BoutiqueService;
import service.IBoutiqueService;

/** Boutiques du propriétaire : recherche et actions. */
public class ListeBoutiques extends EcranModule {

    private static final long serialVersionUID = 1L;

    private final transient IBoutiqueService service = new BoutiqueService();
    private final long proprietaireId;
    private final JTextField champNom;
    private final JTextField champVille;
    private final JComboBox<Object> choixStatut = new JComboBox<>(
            new Object[] {"Tous", StatutBoutique.ACTIVE, StatutBoutique.INACTIVE});
    private final JLabel resultat = new JLabel();
    private final CarteStatistique total;
    private final CarteStatistique actives;
    private final CarteStatistique enAttente;
    private List<Boutique> boutiques = List.of();

    public ListeBoutiques(long proprietaireId) {
        super("Mes boutiques", "Gérez vos ateliers et suivez les demandes à traiter.",
                "Nom", "Patente", "Ville", "Téléphone", "Statut", "En attente");
        largeurs(210, 150, 130, 130, 110, 100);
        this.proprietaireId = proprietaireId;
        total = ajouterStatistique("Boutiques", Theme.texte);
        actives = ajouterStatistique("Actives", Theme.vert);
        enAttente = ajouterStatistique("Demandes en attente", Theme.orange);
        champNom = ajouterRecherche("Rechercher par nom");
        champVille = ajouterRecherche("Ville");
        filtres.add(new JLabel("Statut"));
        filtres.add(choixStatut);
        filtres.add(bouton("Rechercher", this::actualiser));
        filtres.add(resultat);
        actions.add(boutonDanger("Supprimer", this::supprimer));
        actions.add(bouton("Détails", this::afficherDetails));
        actions.add(bouton("Modifier", this::modifier));
        actions.add(bouton("Activer / Désactiver", this::changerStatut));
        actions.add(boutonPrincipal("Ajouter une boutique", this::ajouter));
    }

    @Override
    public void actualiser() {
        StatutBoutique statut = choixStatut.getSelectedItem() instanceof StatutBoutique s ? s : null;
        executer(() -> {
            boutiques = service.rechercher(proprietaireId, champNom.getText(), champVille.getText(), statut);
            modele.setRowCount(0);
            boutiques.forEach(b -> modele.addRow(new Object[] {b.getNom(), b.getPatente(), b.getVille(),
                    b.getTelephone(), b.getStatut(), b.compterDemandesEnAttente()}));
            resultat.setText(boutiques.isEmpty() ? "Aucune boutique trouvée" : boutiques.size() + " boutique(s)");

            // Les cartes comptent toutes les boutiques, même quand le tableau est filtré.
            List<Boutique> toutes = service.rechercher(proprietaireId, "", "", null);
            total.setValeur(toutes.size());
            actives.setValeur(toutes.stream().filter(Boutique::estActive).count());
            enAttente.setValeur(toutes.stream().mapToLong(Boutique::compterDemandesEnAttente).sum());
        });
    }

    private void ajouter() {
        FormulaireBoutique formulaire = new FormulaireBoutique(null);
        if (saisir(formulaire, "Ajouter une boutique", () -> service.creer(formulaire.lire(), proprietaireId))) {
            actualiser();
            informer("La boutique a été créée.");
        }
    }

    private void modifier() {
        Boutique boutique = selection();
        if (boutique == null) {
            return;
        }
        FormulaireBoutique formulaire = new FormulaireBoutique(boutique);
        if (saisir(formulaire, "Modifier une boutique", () -> service.modifier(formulaire.lire(), proprietaireId))) {
            actualiser();
            informer("La boutique a été modifiée.");
        }
    }

    private void afficherDetails() {
        Boutique b = selection();
        if (b != null) {
            informer("Nom : " + b.getNom() + "\nPatente : " + b.getPatente()
                    + "\nAdresse : " + b.getAdresse() + ", " + b.getVille() + "\nTéléphone : " + b.getTelephone()
                    + "\nEmail : " + b.getEmail() + "\nCréée le : " + b.getDateCreation()
                    + "\nStatut : " + b.getStatut() + "\nDescription : "
                    + (b.getDescription() == null ? "" : b.getDescription()));
        }
    }

    private void changerStatut() {
        Boutique b = selection();
        if (b != null && confirmer((b.estActive() ? "Désactiver " : "Activer ") + b.getNom() + " ?")) {
            executer(() -> service.changerStatut(b.getId(), proprietaireId));
            actualiser();
        }
    }

    private void supprimer() {
        Boutique b = selection();
        if (b != null && confirmer("Supprimer définitivement " + b.getNom() + " ?")) {
            executer(() -> service.supprimer(b.getId(), proprietaireId));
            actualiser();
        }
    }

    private Boutique selection() {
        if (table.getSelectedRow() < 0) {
            informer("Sélectionnez d'abord une boutique.");
            return null;
        }
        return boutiques.get(table.getSelectedRow());
    }
}
