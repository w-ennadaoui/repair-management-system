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
    private final JTextField champNom = new JTextField(12);
    private final JTextField champVille = new JTextField(12);
    private final JComboBox<Object> choixStatut = new JComboBox<>(
            new Object[] {"Tous", StatutBoutique.ACTIVE, StatutBoutique.INACTIVE});
    private final JLabel resultat = new JLabel();
    private List<Boutique> boutiques = List.of();

    public ListeBoutiques(long proprietaireId) {
        super("Nom", "Patente", "Ville", "Téléphone", "Statut", "Demandes en attente");
        this.proprietaireId = proprietaireId;
        filtres.add(new JLabel("Nom"));
        filtres.add(champNom);
        filtres.add(new JLabel("Ville"));
        filtres.add(champVille);
        filtres.add(new JLabel("Statut"));
        filtres.add(choixStatut);
        filtres.add(bouton("Rechercher", this::actualiser));
        filtres.add(resultat);
        actions.add(bouton("Ajouter", this::ajouter));
        actions.add(bouton("Détails", this::afficherDetails));
        actions.add(bouton("Modifier", this::modifier));
        actions.add(bouton("Activer / Désactiver", this::changerStatut));
        actions.add(bouton("Supprimer", this::supprimer));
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
