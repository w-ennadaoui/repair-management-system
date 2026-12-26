package service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.hibernate.exception.ConstraintViolationException;

import dao.db.BoutiqueDAO;
import dao.db.DemandeIntegrationDAO;
import dao.entities.Boutique;
import dao.entities.DemandeIntegration;
import dao.entities.StatutDemande;

/** Règles métier des demandes d'intégration. */
public class IntegrationService implements IIntegrationService {

    private final DemandeIntegrationDAO demandeDAO = new DemandeIntegrationDAO();
    private final BoutiqueDAO boutiqueDAO = new BoutiqueDAO();

    @Override
    public void deposer(DemandeIntegration demande, Long boutiqueId) {
        Boutique boutique = boutiqueDAO.trouverParId(boutiqueId);
        if (boutique == null || !boutique.estActive()) {
            throw new ServiceException("Cette boutique n'accepte pas de demandes.");
        }
        valider(demande);
        demande.setBoutique(boutique);
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande.setDateDemande(LocalDateTime.now().withNano(0));
        try {
            demandeDAO.ajouter(demande);
        } catch (ConstraintViolationException e) { // Contrainte UNIQUE de MySQL
            throw new ServiceException("Vous avez déjà une demande en attente pour cette boutique.");
        }
    }

    @Override
    public List<DemandeIntegration> lister(long proprietaireId, StatutDemande statut) {
        return demandeDAO.trouverParProprietaire(proprietaireId).stream()
                .filter(d -> statut == null || d.getStatut() == statut)
                .sorted(Comparator.comparing(DemandeIntegration::getDateDemande).reversed())
                .toList();
    }

    @Override
    public Map<StatutDemande, Long> compterParStatut(long proprietaireId) {
        return demandeDAO.trouverParProprietaire(proprietaireId).stream()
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

    @Override
    public DemandeIntegration trouverCandidatAccepte(Long demandeId, long proprietaireId) {
        DemandeIntegration demande = consulter(demandeId, proprietaireId);
        if (demande.getStatut() != StatutDemande.ACCEPTEE) {
            throw new ServiceException("Cette demande n'a pas été acceptée.");
        }
        return demande;
    }

    // ------------------------------------------------------------ Méthodes internes

    private void traiter(Long demandeId, long proprietaireId, StatutDemande decision, String motif) {
        consulter(demandeId, proprietaireId);
        if (!demandeDAO.traiter(demandeId, decision, motif)) {
            throw new ServiceException("Cette demande a déjà été traitée.");
        }
    }

    /** Un propriétaire n'accède qu'aux demandes de ses propres boutiques. */
    private DemandeIntegration consulter(Long demandeId, long proprietaireId) {
        DemandeIntegration demande = demandeDAO.trouverParId(demandeId);
        if (demande == null || demande.getBoutique().getProprietaireId() != proprietaireId) {
            throw new ServiceException("Cette demande est introuvable ou ne concerne pas votre boutique.");
        }
        return demande;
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
