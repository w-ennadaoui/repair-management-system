package presentation;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import dao.entities.DemandeIntegration;
import dao.entities.StatutDemande;
import service.IIntegrationService;
import service.IntegrationService;

/** Demandes reçues par le propriétaire : consultation, acceptation et refus. */
public class ListeDemandes extends EcranModule {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final transient IIntegrationService service = new IntegrationService();
    private final long proprietaireId;
    private final JComboBox<Object> choixStatut = new JComboBox<>(new Object[] {"Toutes",
            StatutDemande.EN_ATTENTE, StatutDemande.ACCEPTEE, StatutDemande.REFUSEE});
    private final CarteStatistique enAttente;
    private final CarteStatistique acceptees;
    private final CarteStatistique refusees;
    private List<DemandeIntegration> demandes = List.of();

    public ListeDemandes(long proprietaireId) {
        super("Demandes reçues", "Des réparateurs souhaitent rejoindre vos boutiques.",
                "Candidat", "Spécialité", "Expérience", "Boutique", "Date", "Statut");
        largeurs(150, 210, 95, 190, 105, 120);
        this.proprietaireId = proprietaireId;
        enAttente = ajouterStatistique("En attente", Theme.orange);
        acceptees = ajouterStatistique("Acceptées", Theme.vert);
        refusees = ajouterStatistique("Refusées", Theme.rouge);
        choixStatut.addActionListener(e -> actualiser());
        filtres.add(new JLabel("Statut"));
        filtres.add(choixStatut);
        actions.add(bouton("Détails", this::afficherDetails));
        actions.add(boutonDanger("Refuser", this::refuser));
        actions.add(boutonPrincipal("Accepter", this::accepter));
    }

    @Override
    public void actualiser() {
        StatutDemande statut = choixStatut.getSelectedItem() instanceof StatutDemande s ? s : null;
        executer(() -> {
            demandes = service.lister(proprietaireId, statut);
            modele.setRowCount(0);
            demandes.forEach(d -> modele.addRow(new Object[] {d.getNomComplet(), d.getSpecialite(),
                    d.getAnneesExperience() + " an(s)", d.getBoutique().getNom(),
                    d.getDateDemande().format(DATE), d.getStatut()}));

            Map<StatutDemande, Long> nombres = service.compterParStatut(proprietaireId);
            enAttente.setValeur(nombres.getOrDefault(StatutDemande.EN_ATTENTE, 0L));
            acceptees.setValeur(nombres.getOrDefault(StatutDemande.ACCEPTEE, 0L));
            refusees.setValeur(nombres.getOrDefault(StatutDemande.REFUSEE, 0L));
        });
    }

    private void afficherDetails() {
        DemandeIntegration d = selection();
        if (d == null) {
            return;
        }
        String texte = "Candidat : " + d.getNomComplet() + "\nEmail : " + d.getEmail()
                + "\nTéléphone : " + d.getTelephone() + "\nSpécialité : " + d.getSpecialite()
                + "\nStatut : " + d.getStatut();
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
        if (d != null && confirmer("Accepter la demande de " + d.getNomComplet() + " ?")) {
            if (executer(() -> service.accepter(d.getId(), proprietaireId))) {
                informer("Demande acceptée. Le compte réparateur pourra être créé.");
            }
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
            if (executer(() -> service.refuser(d.getId(), proprietaireId, motif.isBlank() ? null : motif.strip()))) {
                informer("Demande refusée.");
            }
            actualiser();
        }
    }

    private DemandeIntegration selection() {
        if (table.getSelectedRow() < 0) {
            informer("Sélectionnez d'abord une demande.");
            return null;
        }
        return demandes.get(table.getSelectedRow());
    }
}
