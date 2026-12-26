package service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.hibernate.exception.ConstraintViolationException;

import dao.db.BoutiqueDAO;
import dao.db.BoutiqueDAOImpl;
import dao.entities.Boutique;
import dao.entities.StatutBoutique;

/** Règles métier des boutiques. */
public class BoutiqueServiceImpl implements BoutiqueService {

    private final BoutiqueDAO boutiqueDAO = new BoutiqueDAOImpl();

    // ------------------------------------------------------------ Propriétaire

    @Override
    public void creer(Boutique boutique, long proprietaireId) {
        valider(boutique);
        boutique.setProprietaireId(proprietaireId);
        boutique.setStatut(StatutBoutique.ACTIVE);
        try {
            boutiqueDAO.save(boutique);
        } catch (ConstraintViolationException e) { // Contrainte UNIQUE de MySQL
            throw new ServiceException("Cette patente est déjà utilisée par une autre boutique.");
        }
    }

    @Override
    public void modifier(Boutique boutique, long proprietaireId) {
        Boutique existante = consulter(boutique.getId(), proprietaireId);
        valider(boutique);
        boutique.setProprietaireId(proprietaireId);
        boutique.setStatut(existante.getStatut());
        boutique.setDateCreation(existante.getDateCreation());
        try {
            boutiqueDAO.update(boutique);
        } catch (ConstraintViolationException e) {
            throw new ServiceException("Cette patente est déjà utilisée par une autre boutique.");
        }
    }

    @Override
    public Boutique consulter(Long id, long proprietaireId) {
        Boutique boutique = boutiqueDAO.findById(id);
        if (boutique == null || boutique.getProprietaireId() != proprietaireId) {
            throw new ServiceException("Cette boutique est introuvable ou ne vous appartient pas.");
        }
        return boutique;
    }

    @Override
    public List<Boutique> rechercher(long proprietaireId, String nom, String ville, StatutBoutique statut) {
        return filtrer(boutiqueDAO.findByProprietaire(proprietaireId), nom, ville, statut);
    }

    @Override
    public void changerStatut(Long id, long proprietaireId) {
        Boutique boutique = consulter(id, proprietaireId);
        boutique.setStatut(boutique.estActive() ? StatutBoutique.INACTIVE : StatutBoutique.ACTIVE);
        boutiqueDAO.update(boutique);
    }

    @Override
    public void supprimer(Long id, long proprietaireId) {
        try {
            boutiqueDAO.delete(consulter(id, proprietaireId));
        } catch (ConstraintViolationException e) { // Clé étrangère : des demandes existent
            throw new ServiceException("Cette boutique possède un historique : désactivez-la plutôt.");
        }
    }

    @Override
    public Map<StatutBoutique, Long> compterParStatut(long proprietaireId) {
        return boutiqueDAO.findByProprietaire(proprietaireId).stream()
                .collect(Collectors.groupingBy(Boutique::getStatut, Collectors.counting()));
    }

    // ------------------------------------------------------------ Recherche publique

    @Override
    public List<Boutique> rechercherPubliques(String nom, String ville) {
        return filtrer(boutiqueDAO.findAll(), nom, ville, StatutBoutique.ACTIVE);
    }

    // ------------------------------------------------------------ Méthodes internes

    private List<Boutique> filtrer(List<Boutique> boutiques, String nom, String ville, StatutBoutique statut) {
        return boutiques.stream()
                .filter(b -> contient(b.getNom(), nom))
                .filter(b -> contient(b.getVille(), ville))
                .filter(b -> statut == null || b.getStatut() == statut)
                .sorted(Comparator.comparing(Boutique::getNom, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private boolean contient(String texte, String critere) {
        return critere == null || texte.toLowerCase().contains(critere.strip().toLowerCase());
    }

    private void valider(Boutique b) {
        b.setNom(Validation.obligatoire(b.getNom(), "Nom", 100));
        b.setPatente(Validation.obligatoire(b.getPatente(), "Patente", 30).toUpperCase());
        b.setAdresse(Validation.obligatoire(b.getAdresse(), "Adresse", 255));
        b.setVille(Validation.obligatoire(b.getVille(), "Ville", 80));
        b.setTelephone(Validation.telephone(b.getTelephone()));
        b.setEmail(Validation.email(b.getEmail()));
    }
}
