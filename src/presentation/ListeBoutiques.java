package presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.entities.Boutique;
import dao.entities.StatutBoutique;
import service.BoutiqueService;
import service.BoutiqueServiceImpl;

/** Boutiques du propriétaire : statistiques, recherche et actions. */
public class ListeBoutiques extends JPanel {

    private static final long serialVersionUID = 1L;

    private final BoutiqueService service = new BoutiqueServiceImpl();
    private final long proprietaireId;
    private final JLabel statistiques = new JLabel(" ");
    private final JTextField champNom = new JTextField(12);
    private final JTextField champVille = new JTextField(12);
    private final JComboBox<Object> choixStatut = new JComboBox<>(
            new Object[] {"Tous", StatutBoutique.ACTIVE, StatutBoutique.INACTIVE});
    private final JTable table = MainBoutique.creerTable("Nom", "Patente", "Ville", "Téléphone", "Email", "Statut");
    private List<Boutique> boutiques = List.of();

    public ListeBoutiques(long proprietaireId) {
        super(new BorderLayout(8, 8));
        this.proprietaireId = proprietaireId;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtres.add(new JLabel("Nom"));
        filtres.add(champNom);
        filtres.add(new JLabel("Ville"));
        filtres.add(champVille);
        filtres.add(new JLabel("Statut"));
        filtres.add(choixStatut);
        filtres.add(bouton("Rechercher", this::actualiser));

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(statistiques, BorderLayout.NORTH);
        haut.add(filtres, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(bouton("Ajouter", this::ajouter));
        actions.add(bouton("Détails", this::afficherDetails));
        actions.add(bouton("Modifier", this::modifier));
        actions.add(bouton("Activer / Désactiver", this::changerStatut));
        actions.add(bouton("Supprimer", this::supprimer));

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    public void actualiser() {
        StatutBoutique statut = choixStatut.getSelectedItem() instanceof StatutBoutique s ? s : null;
        MainBoutique.executer(this, () -> {
            boutiques = service.rechercher(proprietaireId, champNom.getText(), champVille.getText(), statut);
            DefaultTableModel modele = (DefaultTableModel) table.getModel();
            modele.setRowCount(0);
            boutiques.forEach(b -> modele.addRow(new Object[] {b.getNom(), b.getPatente(), b.getVille(),
                    b.getTelephone(), b.getEmail(), b.getStatut()}));

            Map<StatutBoutique, Long> nombres = service.compterParStatut(proprietaireId);
            statistiques.setText("Boutiques actives : " + nombres.getOrDefault(StatutBoutique.ACTIVE, 0L)
                    + "     Inactives : " + nombres.getOrDefault(StatutBoutique.INACTIVE, 0L));
        });
    }

    private void ajouter() {
        ouvrirFormulaire(null);
    }

    private void modifier() {
        Boutique boutique = selection();
        if (boutique != null) {
            ouvrirFormulaire(boutique);
        }
    }

    /** Si la saisie est refusée, le formulaire se rouvre avec les mêmes valeurs. */
    private void ouvrirFormulaire(Boutique boutique) {
        FormulaireBoutique formulaire = new FormulaireBoutique(boutique);
        String titre = boutique == null ? "Ajouter une boutique" : "Modifier une boutique";
        boolean enregistree = false;
        while (!enregistree && JOptionPane.showConfirmDialog(this, formulaire, titre,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            enregistree = MainBoutique.executer(this, () -> {
                if (boutique == null) {
                    service.creer(formulaire.lire(), proprietaireId);
                } else {
                    service.modifier(formulaire.lire(), proprietaireId);
                }
            });
        }
        actualiser();
    }

    private void afficherDetails() {
        Boutique b = selection();
        if (b != null) {
            JOptionPane.showMessageDialog(this, "Nom : " + b.getNom() + "\nPatente : " + b.getPatente()
                    + "\nAdresse : " + b.getAdresse() + ", " + b.getVille() + "\nTéléphone : " + b.getTelephone()
                    + "\nEmail : " + b.getEmail() + "\nCréée le : " + b.getDateCreation()
                    + "\nStatut : " + b.getStatut() + "\nDescription : "
                    + (b.getDescription() == null ? "" : b.getDescription()),
                    "Détails de la boutique", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void changerStatut() {
        Boutique b = selection();
        if (b != null && MainBoutique.confirmer(this, (b.estActive() ? "Désactiver " : "Activer ") + b.getNom() + " ?")) {
            MainBoutique.executer(this, () -> service.changerStatut(b.getId(), proprietaireId));
            actualiser();
        }
    }

    private void supprimer() {
        Boutique b = selection();
        if (b != null && MainBoutique.confirmer(this, "Supprimer définitivement " + b.getNom() + " ?")) {
            MainBoutique.executer(this, () -> service.supprimer(b.getId(), proprietaireId));
            actualiser();
        }
    }

    private Boutique selection() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une boutique.");
            return null;
        }
        return boutiques.get(table.getSelectedRow());
    }

    private JButton bouton(String texte, Runnable action) {
        JButton bouton = new JButton(texte);
        bouton.addActionListener(e -> action.run());
        return bouton;
    }
}
