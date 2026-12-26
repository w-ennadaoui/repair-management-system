package presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import dao.entities.Boutique;
import dao.entities.DemandeIntegration;
import service.BoutiqueService;
import service.BoutiqueServiceImpl;
import service.IntegrationService;
import service.IntegrationServiceImpl;

/**
 * Espace du candidat, sans compte : chercher une boutique et demander à la
 * rejoindre. La patente, l'email et le propriétaire ne sont jamais affichés.
 */
public class RechercheBoutique extends JPanel {

    private static final long serialVersionUID = 1L;

    private final BoutiqueService boutiqueService = new BoutiqueServiceImpl();
    private final IntegrationService integrationService = new IntegrationServiceImpl();
    private final JTextField champNom = new JTextField(14);
    private final JTextField champVille = new JTextField(14);
    private final JTable table = MainBoutique.creerTable("Nom", "Ville", "Adresse", "Téléphone", "Description");
    private List<Boutique> boutiques = List.of();

    public RechercheBoutique() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton rechercher = new JButton("Rechercher");
        rechercher.addActionListener(e -> actualiser());
        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtres.add(new JLabel("Nom"));
        filtres.add(champNom);
        filtres.add(new JLabel("Ville"));
        filtres.add(champVille);
        filtres.add(rechercher);

        JButton rejoindre = new JButton("Demander à rejoindre cette boutique");
        rejoindre.addActionListener(e -> envoyerDemande());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(rejoindre);

        add(filtres, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    public void actualiser() {
        MainBoutique.executer(this, () -> {
            boutiques = boutiqueService.rechercherPubliques(champNom.getText(), champVille.getText());
            DefaultTableModel modele = (DefaultTableModel) table.getModel();
            modele.setRowCount(0);
            boutiques.forEach(b -> modele.addRow(new Object[] {b.getNom(), b.getVille(), b.getAdresse(),
                    b.getTelephone(), b.getDescription()}));
        });
    }

    private void envoyerDemande() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une boutique.");
            return;
        }
        Boutique boutique = boutiques.get(table.getSelectedRow());
        JTextField nom = new JTextField(24);
        JTextField prenom = new JTextField();
        JTextField email = new JTextField();
        JTextField telephone = new JTextField();
        JTextField specialite = new JTextField();
        JSpinner experience = new JSpinner(new SpinnerNumberModel(0, 0, 60, 1));
        JTextField message = new JTextField();

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 8, 8));
        formulaire.add(new JLabel("Nom *"));
        formulaire.add(nom);
        formulaire.add(new JLabel("Prénom *"));
        formulaire.add(prenom);
        formulaire.add(new JLabel("Email *"));
        formulaire.add(email);
        formulaire.add(new JLabel("Téléphone *"));
        formulaire.add(telephone);
        formulaire.add(new JLabel("Spécialité *"));
        formulaire.add(specialite);
        formulaire.add(new JLabel("Années d'expérience"));
        formulaire.add(experience);
        formulaire.add(new JLabel("Message *"));
        formulaire.add(message);

        // Si la saisie est refusée, le formulaire se rouvre avec les mêmes valeurs.
        while (JOptionPane.showConfirmDialog(this, formulaire, "Rejoindre " + boutique.getNom(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            DemandeIntegration demande = new DemandeIntegration();
            demande.setNomCandidat(nom.getText());
            demande.setPrenomCandidat(prenom.getText());
            demande.setEmail(email.getText());
            demande.setTelephone(telephone.getText());
            demande.setSpecialite(specialite.getText());
            demande.setAnneesExperience((Integer) experience.getValue());
            demande.setMessage(message.getText());
            if (MainBoutique.executer(this, () -> integrationService.envoyer(demande, boutique.getId()))) {
                JOptionPane.showMessageDialog(this, "Votre demande a été envoyée.");
                return;
            }
        }
    }
}
