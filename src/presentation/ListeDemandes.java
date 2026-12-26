package presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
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
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import dao.entities.DemandeIntegration;
import dao.entities.StatutDemande;
import service.IntegrationService;
import service.IntegrationServiceImpl;

/** Demandes reçues par le propriétaire, historique compris. */
public class ListeDemandes extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final IntegrationService service = new IntegrationServiceImpl();
    private final long proprietaireId;
    private final JLabel statistiques = new JLabel(" ");
    private final JComboBox<Object> choixStatut = new JComboBox<>(new Object[] {"Toutes",
            StatutDemande.EN_ATTENTE, StatutDemande.ACCEPTEE, StatutDemande.REFUSEE});
    private final JTable table = MainBoutique.creerTable("Candidat", "Spécialité", "Expérience", "Boutique", "Date", "Statut");
    private List<DemandeIntegration> demandes = List.of();

    public ListeDemandes(long proprietaireId) {
        super(new BorderLayout(8, 8));
        this.proprietaireId = proprietaireId;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtres.add(new JLabel("Statut"));
        filtres.add(choixStatut);
        choixStatut.addActionListener(e -> actualiser());

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(statistiques, BorderLayout.NORTH);
        haut.add(filtres, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(bouton("Détails", this::afficherDetails));
        actions.add(bouton("Accepter", this::accepter));
        actions.add(bouton("Refuser", this::refuser));

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    public void actualiser() {
        StatutDemande statut = choixStatut.getSelectedItem() instanceof StatutDemande s ? s : null;
        MainBoutique.executer(this, () -> {
            demandes = service.lister(proprietaireId, statut);
            DefaultTableModel modele = (DefaultTableModel) table.getModel();
            modele.setRowCount(0);
            demandes.forEach(d -> modele.addRow(new Object[] {d.getPrenomCandidat() + " " + d.getNomCandidat(),
                    d.getSpecialite(), d.getAnneesExperience() + " an(s)", d.getBoutique().getNom(),
                    d.getDateDemande().format(DATE), d.getStatut()}));

            Map<StatutDemande, Long> nombres = service.compterParStatut(proprietaireId);
            statistiques.setText("En attente : " + nombres.getOrDefault(StatutDemande.EN_ATTENTE, 0L)
                    + "     Acceptées : " + nombres.getOrDefault(StatutDemande.ACCEPTEE, 0L)
                    + "     Refusées : " + nombres.getOrDefault(StatutDemande.REFUSEE, 0L));
        });
    }

    private void afficherDetails() {
        DemandeIntegration d = selection();
        if (d == null) {
            return;
        }
        String texte = "Candidat : " + d.getPrenomCandidat() + " " + d.getNomCandidat()
                + "\nEmail : " + d.getEmail() + "\nTéléphone : " + d.getTelephone()
                + "\nSpécialité : " + d.getSpecialite() + "\nStatut : " + d.getStatut();
        if (d.getDateTraitement() != null) {
            texte += "\nTraitée le : " + d.getDateTraitement().format(DATE);
        }
        if (d.getMotifRefus() != null) {
            texte += "\nMotif du refus : " + d.getMotifRefus();
        }
        JTextArea zone = new JTextArea(texte + "\n\n" + d.getMessage(), 12, 40);
        zone.setEditable(false);
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(zone), "Détails de la demande", JOptionPane.PLAIN_MESSAGE);
    }

    private void accepter() {
        DemandeIntegration d = selection();
        if (d != null && MainBoutique.confirmer(this, "Accepter la demande de " + d.getPrenomCandidat() + " ?")) {
            MainBoutique.executer(this, () -> service.accepter(d.getId(), proprietaireId));
            actualiser();
        }
    }

    private void refuser() {
        DemandeIntegration d = selection();
        if (d == null) {
            return;
        }
        String motif = JOptionPane.showInputDialog(this, "Motif du refus (facultatif) :");
        if (motif != null) { // null = bouton Annuler
            MainBoutique.executer(this, () -> service.refuser(d.getId(), proprietaireId, motif));
            actualiser();
        }
    }

    private DemandeIntegration selection() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une demande.");
            return null;
        }
        return demandes.get(table.getSelectedRow());
    }

    private JButton bouton(String texte, Runnable action) {
        JButton bouton = new JButton(texte);
        bouton.addActionListener(e -> action.run());
        return bouton;
    }
}
