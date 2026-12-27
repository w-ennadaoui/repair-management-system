package service;

import java.util.List;
import java.util.Map;

import dao.db.BoutiqueDAO;
import dao.db.DemandeIntegrationDAO;
import dao.db.HibernateUtil;
import dao.db.IGenericDAO;
import dao.entities.Boutique;
import dao.entities.DemandeIntegration;
import dao.entities.StatutBoutique;
import dao.entities.StatutDemande;

/** Tests sur un vrai MySQL. Refuse de démarrer si la base ne finit pas par « _test ». */
public class TestModuleBoutiques {

    private static final long PROPRIETAIRE_A = 800001;
    private static final long PROPRIETAIRE_B = 800002;

    private static final IBoutiqueService boutiques = new BoutiqueService();
    private static final IIntegrationService integration = new IntegrationService();
    private static int echecs;

    public static void main(String[] args) {
        String base = HibernateUtil.getSessionFactory()
                .fromSession(session -> session.doReturningWork(connexion -> connexion.getCatalog()));
        if (!base.endsWith("_test")) {
            System.err.println("Tests annulés : " + base + " n'est pas une base de test.");
            System.exit(2);
        }
        nettoyer();
        try {
            testerBoutiques();
            testerDemandes();
        } finally {
            nettoyer();
        }
        System.out.println(echecs == 0 ? "Tous les tests sont réussis" : echecs + " échec(s)");
        System.exit(echecs);
    }

    private static void testerBoutiques() {
        Boutique atlas = boutique("Atlas Test", "test-0001", "Témara");
        boutiques.creer(atlas, PROPRIETAIRE_A);
        verifier("Création d'une boutique",
                boutiques.consulter(atlas.getId(), PROPRIETAIRE_A).getPatente().equals("TEST-0001"));
        refuser("Patente déjà utilisée", "déjà utilisée",
                () -> boutiques.creer(boutique("Copie", "TEST-0001", "Salé"), PROPRIETAIRE_B));
        refuser("Champ obligatoire vide", "obligatoire",
                () -> boutiques.creer(boutique(" ", "TEST-0009", "Rabat"), PROPRIETAIRE_A));
        testerContrainteUnique();

        boutiques.creer(boutique("Zed", "TEST-0002", "Tanger"), PROPRIETAIRE_A);
        verifier("Recherche par nom", chercher("ATLAS", null).equals(List.of("Atlas Test")));
        verifier("Recherche par ville, sans accent", chercher("", "temara").equals(List.of("Atlas Test")));
        verifier("Tri par nom", chercher(null, null).equals(List.of("Atlas Test", "Zed")));
        verifier("Recherche par patente", boutiques.trouverParPatente("test-0002").getNom().equals("Zed")
                && boutiques.trouverParPatente("INCONNUE") == null);

        Boutique saisie = boutique("Atlas Modifié", "TEST-0001", "Témara");
        saisie.setId(atlas.getId());
        boutiques.modifier(saisie, PROPRIETAIRE_A);
        Boutique relue = boutiques.consulter(atlas.getId(), PROPRIETAIRE_A);
        verifier("Modification, en gardant sa patente", relue.getNom().equals("Atlas Modifié")
                && relue.estActive() && relue.getDateCreation() != null);

        boutiques.changerStatut(atlas.getId(), PROPRIETAIRE_A);
        verifier("Boutique inactive : invisible pour les candidats", !visible("Atlas Modifié"));
        boutiques.changerStatut(atlas.getId(), PROPRIETAIRE_A);
        verifier("Boutique réactivée : visible", visible("Atlas Modifié"));

        refuser("Consultation par un autre propriétaire", "appartient pas",
                () -> boutiques.consulter(atlas.getId(), PROPRIETAIRE_B));
        refuser("Modification par un autre propriétaire", "appartient pas",
                () -> boutiques.modifier(saisie, PROPRIETAIRE_B));
        refuser("Suppression par un autre propriétaire", "appartient pas",
                () -> boutiques.supprimer(atlas.getId(), PROPRIETAIRE_B));
    }

    /** Contourne le service : MySQL refuse aussi le doublon et la transaction est annulée. */
    private static void testerContrainteUnique() {
        Boutique copie = boutique("Copie", "TEST-0001", "Salé");
        copie.setProprietaireId(PROPRIETAIRE_B);
        copie.setStatut(StatutBoutique.ACTIVE);
        try {
            new BoutiqueDAO().ajouter(copie);
            verifier("Contrainte UNIQUE de MySQL", false);
        } catch (org.hibernate.exception.ConstraintViolationException e) {
            verifier("Contrainte UNIQUE de MySQL et rollback",
                    boutiques.rechercher(PROPRIETAIRE_B, null, null, null).isEmpty());
        }
    }

    private static void testerDemandes() {
        Long boutiqueId = boutiques.trouverParPatente("TEST-0001").getId();
        integration.deposer(demande("a@example.com"), boutiqueId);
        integration.deposer(demande("b@example.com"), boutiqueId);
        List<DemandeIntegration> enAttente = integration.lister(PROPRIETAIRE_A, StatutDemande.EN_ATTENTE);
        verifier("Dépôt sans compte et consultation par le propriétaire", enAttente.size() == 2
                && enAttente.get(0).getBoutique().getId().equals(boutiqueId));
        verifier("Un autre propriétaire ne voit pas ces demandes",
                integration.lister(PROPRIETAIRE_B, null).isEmpty());
        verifier("Relation @OneToMany : demandes de la boutique",
                boutiques.rechercher(PROPRIETAIRE_A, "Atlas", null, null).get(0).compterDemandesEnAttente() == 2);
        refuser("Double demande en attente", "déjà une demande",
                () -> integration.deposer(demande("A@example.com"), boutiqueId));

        Long premiere = enAttente.get(0).getId();
        Long seconde = enAttente.get(1).getId();
        refuser("Demande d'une autre boutique : acceptation", "ne concerne pas",
                () -> integration.accepter(premiere, PROPRIETAIRE_B));
        refuser("Demande d'une autre boutique : refus", "ne concerne pas",
                () -> integration.refuser(premiere, PROPRIETAIRE_B, null));
        refuser("Candidat non accepté transmis à Mehdi", "pas été acceptée",
                () -> integration.trouverCandidatAccepte(premiere, PROPRIETAIRE_A));

        integration.accepter(premiere, PROPRIETAIRE_A);
        DemandeIntegration candidat = integration.trouverCandidatAccepte(premiere, PROPRIETAIRE_A);
        verifier("Acceptation, candidat disponible pour Mehdi", candidat.getDateTraitement() != null
                && candidat.getBoutique().getId().equals(boutiqueId));
        integration.refuser(seconde, PROPRIETAIRE_A, "Équipe complète");
        DemandeIntegration refusee = integration.lister(PROPRIETAIRE_A, StatutDemande.REFUSEE).get(0);
        verifier("Refus avec motif", refusee.getMotifRefus().equals("Équipe complète"));
        verifier("Nombre de demandes par statut", integration.compterParStatut(PROPRIETAIRE_A)
                .equals(Map.of(StatutDemande.ACCEPTEE, 1L, StatutDemande.REFUSEE, 1L)));
        refuser("Demande déjà traitée", "déjà été traitée",
                () -> integration.refuser(premiere, PROPRIETAIRE_A, "Trop tard"));

        refuser("Suppression d'une boutique avec demandes", "désactivez-la",
                () -> boutiques.supprimer(boutiqueId, PROPRIETAIRE_A));
        boutiques.changerStatut(boutiqueId, PROPRIETAIRE_A);
        refuser("Demande à une boutique inactive", "n'accepte pas",
                () -> integration.deposer(demande("c@example.com"), boutiqueId));
        boutiques.supprimer(boutiques.trouverParPatente("TEST-0002").getId(), PROPRIETAIRE_A);
        verifier("Suppression d'une boutique sans demande", boutiques.trouverParPatente("TEST-0002") == null);
    }

    // ------------------------------------------------------------ Outils

    private static List<String> chercher(String nom, String ville) {
        return boutiques.rechercher(PROPRIETAIRE_A, nom, ville, null).stream().map(Boutique::getNom).toList();
    }

    private static boolean visible(String nom) {
        return boutiques.rechercherActives(null, null).stream().anyMatch(b -> b.getNom().equals(nom));
    }

    private static void verifier(String nom, boolean reussi) {
        System.out.println((reussi ? "[OK]    " : "[ÉCHEC] ") + nom);
        echecs += reussi ? 0 : 1;
    }

    /** Vérifie qu'une action interdite lance bien une ServiceException. */
    private static void refuser(String nom, String messageAttendu, Runnable action) {
        try {
            action.run();
            verifier(nom + " : aurait dû être refusé", false);
        } catch (ServiceException e) {
            verifier(nom + " : refusé", e.getMessage().contains(messageAttendu));
        }
    }

    private static Boutique boutique(String nom, String patente, String ville) {
        return Boutique.builder()
                .nom(nom)
                .patente(patente)
                .adresse("1 rue du Test")
                .ville(ville)
                .telephone("0612345678")
                .email("test@example.com")
                .build();
    }

    private static DemandeIntegration demande(String email) {
        return DemandeIntegration.builder()
                .nomCandidat("Test")
                .prenomCandidat("Candidat")
                .email(email)
                .telephone("0612345678")
                .specialite("Écrans")
                .anneesExperience(2)
                .message("Bonjour")
                .build();
    }

    private static void nettoyer() {
        DemandeIntegrationDAO demandeDAO = new DemandeIntegrationDAO();
        BoutiqueDAO boutiqueDAO = new BoutiqueDAO();
        for (long proprietaire : new long[] {PROPRIETAIRE_A, PROPRIETAIRE_B}) {
            supprimerTout(demandeDAO, demandeDAO.trouverParProprietaire(proprietaire));
            supprimerTout(boutiqueDAO, boutiqueDAO.trouverParProprietaire(proprietaire));
        }
    }

    /** Méthode générique : fonctionne avec le DAO de n'importe quelle entité. */
    private static <T> void supprimerTout(IGenericDAO<T, Long> dao, List<T> entites) {
        entites.forEach(dao::supprimer);
    }
}
