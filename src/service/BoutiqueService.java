package service;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;

import org.hibernate.exception.ConstraintViolationException;

import dao.db.BoutiqueDAO;
import dao.entities.Boutique;
import dao.entities.StatutBoutique;

/** Règles métier des boutiques. */
public class BoutiqueService implements IBoutiqueService {

    private final BoutiqueDAO boutiqueDAO = new BoutiqueDAO();

    @Override
    public void creer(Boutique boutique, long proprietaireId) {
        valider(boutique);
        verifierPatente(boutique);
        boutique.setProprietaireId(proprietaireId);
        boutique.setStatut(StatutBoutique.ACTIVE);
        try {
            boutiqueDAO.ajouter(boutique);
        } catch (ConstraintViolationException e) { // Deux créations au même moment
            throw new ServiceException("Cette patente est déjà utilisée par une autre boutique.");
        }
    }

    @Override
    public void modifier(Boutique boutique, long proprietaireId) {
        Boutique existante = consulter(boutique.getId(), proprietaireId);
        valider(boutique);
        verifierPatente(boutique);
        boutique.setProprietaireId(proprietaireId);
        boutique.setStatut(existante.getStatut());
        boutique.setDateCreation(existante.getDateCreation());
        try {
            boutiqueDAO.modifier(boutique);
        } catch (ConstraintViolationException e) {
            throw new ServiceException("Cette patente est déjà utilisée par une autre boutique.");
        }
    }

    @Override
    public void changerStatut(Long id, long proprietaireId) {
        Boutique boutique = consulter(id, proprietaireId);
        boutique.setStatut(boutique.estActive() ? StatutBoutique.INACTIVE : StatutBoutique.ACTIVE);
        boutiqueDAO.modifier(boutique);
    }

    @Override
    public void supprimer(Long id, long proprietaireId) {
        try {
            boutiqueDAO.supprimer(consulter(id, proprietaireId));
        } catch (ConstraintViolationException e) { // Clé étrangère : des demandes existent
            throw new ServiceException("Cette boutique a reçu des demandes : désactivez-la plutôt.");
        }
    }

    @Override
    public Boutique consulter(Long id, long proprietaireId) {
        Boutique boutique = boutiqueDAO.trouverParId(id);
        if (boutique == null || boutique.getProprietaireId() != proprietaireId) {
            throw new ServiceException("Cette boutique est introuvable ou ne vous appartient pas.");
        }
        return boutique;
    }

    @Override
    public List<Boutique> rechercher(long proprietaireId, String nom, String ville, StatutBoutique statut) {
        return filtrer(boutiqueDAO.trouverParProprietaire(proprietaireId), nom, ville, statut);
    }

    @Override
    public List<Boutique> rechercherActives(String nom, String ville) {
        return filtrer(boutiqueDAO.lister(), nom, ville, StatutBoutique.ACTIVE);
    }

    @Override
    public Boutique trouverParPatente(String patente) {
        return boutiqueDAO.trouverParPatente(patente.strip().toUpperCase());
    }

    // ------------------------------------------------------------ Méthodes internes

    private List<Boutique> filtrer(List<Boutique> boutiques, String nom, String ville, StatutBoutique statut) {
        return boutiques.stream()
                .filter(b -> contient(b.getNom(), nom))
                .filter(b -> contient(b.getVille(), ville))
                .filter(b -> statut == null || b.getStatut() == statut)
                .sorted(Comparator.comparing(b -> simplifier(b.getNom())))
                .toList();
    }

    private boolean contient(String texte, String critere) {
        return critere == null || simplifier(texte).contains(simplifier(critere));
    }

    /** Enlève les accents et les majuscules : « temara » trouve « Témara ». */
    private String simplifier(String texte) {
        return Normalizer.normalize(texte.strip(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    /** Une boutique modifiée peut garder sa propre patente. */
    private void verifierPatente(Boutique boutique) {
        Boutique trouvee = boutiqueDAO.trouverParPatente(boutique.getPatente());
        if (trouvee != null && !trouvee.getId().equals(boutique.getId())) {
            throw new ServiceException("Cette patente est déjà utilisée par une autre boutique.");
        }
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
