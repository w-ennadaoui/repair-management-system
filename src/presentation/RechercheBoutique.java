package presentation;

import java.util.List;

import javax.swing.JLabel;
import javax.swing.JTextField;

import dao.entities.Boutique;
import service.BoutiqueService;
import service.IBoutiqueService;
import service.IIntegrationService;
import service.IntegrationService;

/**
 * Espace du candidat, sans compte : chercher une boutique et demander à la
 * rejoindre. La patente, l'email et le propriétaire ne sont jamais affichés.
 */
public class RechercheBoutique extends EcranModule {

    private static final long serialVersionUID = 1L;

    private final transient IBoutiqueService boutiqueService = new BoutiqueService();
    private final transient IIntegrationService integrationService = new IntegrationService();
    private final JTextField champNom = new JTextField(14);
    private final JTextField champVille = new JTextField(14);
    private final JLabel resultat = new JLabel();
    private List<Boutique> boutiques = List.of();

    public RechercheBoutique() {
        super("Nom", "Ville", "Adresse", "Téléphone", "Description");
        filtres.add(new JLabel("Nom"));
        filtres.add(champNom);
        filtres.add(new JLabel("Ville"));
        filtres.add(champVille);
        filtres.add(bouton("Rechercher", this::actualiser));
        filtres.add(resultat);
        actions.add(bouton("Demander à rejoindre cette boutique", this::deposerDemande));
    }

    @Override
    public void actualiser() {
        executer(() -> {
            boutiques = boutiqueService.rechercherActives(champNom.getText(), champVille.getText());
            modele.setRowCount(0);
            boutiques.forEach(b -> modele.addRow(new Object[] {b.getNom(), b.getVille(), b.getAdresse(),
                    b.getTelephone(), b.getDescription()}));
            resultat.setText(boutiques.isEmpty() ? "Aucune boutique trouvée" : boutiques.size() + " boutique(s)");
        });
    }

    private void deposerDemande() {
        if (table.getSelectedRow() < 0) {
            informer("Sélectionnez d'abord une boutique.");
            return;
        }
        Boutique boutique = boutiques.get(table.getSelectedRow());
        FormulaireDemande formulaire = new FormulaireDemande();
        if (saisir(formulaire, "Rejoindre " + boutique.getNom(),
                () -> integrationService.deposer(formulaire.lire(), boutique.getId()))) {
            informer("Votre demande a été envoyée au propriétaire.");
        }
    }
}
