package service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.hibernate.exception.ConstraintViolationException;

import dao.db.BoutiqueDAO;
import dao.db.BoutiqueDAOImpl;
import dao.db.DemandeIntegrationDAO;
import dao.db.DemandeIntegrationDAOImpl;
import dao.entities.Boutique;
import dao.entities.DemandeIntegration;
import dao.entities.StatutDemande;

/** Règles métier des demandes d'intégration. */
public class IntegrationServiceImpl implements IntegrationService {

    private final DemandeIntegrationDAO demandeDAO = new DemandeIntegrationDAOImpl();
    private final BoutiqueDAO boutiqueDAO = new BoutiqueDAOImpl();

    @Override
    public void envoyer(DemandeIntegration demande, Long boutiqueId) {
        Boutique boutique = boutiqueDAO.findById(boutiqueId);
        if (boutique == null || !boutique.estActive()) {
            throw new ServiceException("Cette boutique n'accepte pas de demandes.");
        }
        valider(demande);
        demande.setBoutique(boutique);
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande.setDateDemande(LocalDateTime.now().withNano(0));
        try {
            demandeDAO.save(demande);
        } catch (ConstraintViolationException e) { // Contrainte UNIQUE de MySQL
            throw new ServiceException("Vous avez déjà une demande en attente pour cette boutique.");
        }
    }

    @Override
    public List<DemandeIntegration> lister(long proprietaireId, StatutDemande statut) {
        return demandeDAO.findByProprietaire(proprietaireId).stream()
                .filter(d -> statut == null || d.getStatut() == statut)
                .toList();
    }

    @Override
    public Map<StatutDemande, Long> compterParStatut(long proprietaireId) {
        return demandeDAO.findByProprietaire(proprietaireId).stream()
                .collect(Collectors.groupingBy(DemandeIntegration::getStatut, Collectors.counting()));
    }

    @Override
    public void accepter(Long demandeId, long proprietaireId) {
        traiter(demandeId, proprietaireId, StatutDemande.ACCEPTEE, null);
    }

    @Override
    public void refuser(Long demandeId, long proprietaireId, String motif) {
        if (motif != null && motif.length() > 500) {
            throw new ServiceException("Le motif ne doit pas dépasser 500 caractères.");
        }
        traiter(demandeId, proprietaireId, StatutDemande.REFUSEE, motif);
    }

    private void traiter(Long demandeId, long proprietaireId, StatutDemande decision, String motif) {
        DemandeIntegration demande = demandeDAO.findById(demandeId);
        if (demande == null || demande.getBoutique().getProprietaireId() != proprietaireId) {
            throw new ServiceException("Cette demande est introuvable ou ne vous concerne pas.");
        }
        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new ServiceException("Cette demande a déjà été traitée.");
        }
        demande.setStatut(decision);
        demande.setMotifRefus(motif);
        demande.setDateTraitement(LocalDateTime.now().withNano(0));
        demandeDAO.update(demande);
    }

    private void valider(DemandeIntegration d) {
        d.setNomCandidat(Validation.obligatoire(d.getNomCandidat(), "Nom", 80));
        d.setPrenomCandidat(Validation.obligatoire(d.getPrenomCandidat(), "Prénom", 80));
        d.setEmail(Validation.email(d.getEmail()));
        d.setTelephone(Validation.telephone(d.getTelephone()));
        d.setSpecialite(Validation.obligatoire(d.getSpecialite(), "Spécialité", 120));
        d.setMessage(Validation.obligatoire(d.getMessage(), "Message", 2000));
        if (d.getAnneesExperience() < 0) {
            throw new ServiceException("L'expérience ne peut pas être négative.");
        }
    }
}
