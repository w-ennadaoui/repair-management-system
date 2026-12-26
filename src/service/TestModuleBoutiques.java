package service;

import java.util.List;

import dao.db.BoutiqueDAO;
import dao.db.BoutiqueDAOImpl;
import dao.db.DemandeIntegrationDAO;
import dao.db.DemandeIntegrationDAOImpl;
import dao.db.HibernateUtil;
import dao.entities.Boutique;
import dao.entities.DemandeIntegration;
import dao.entities.StatutBoutique;
import dao.entities.StatutDemande;

/** Tests sur un vrai MySQL. Refuse de démarrer si la base ne finit pas par « _test ». */
public class TestModuleBoutiques {

    private static final long A = 800001;
    private static final long B = 800002;

    private static final BoutiqueService boutiques = new BoutiqueServiceImpl();
    private static final IntegrationService integration = new IntegrationServiceImpl();
    private static int echecs;

    public static void main(String[] args) {
        String base = HibernateUtil.getSessionFactory()
                .fromSession(s -> s.doReturningWork(connexion -> connexion.getCatalog()));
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
        Boutique b = boutique("Atlas Test", "test-0001", "Rabat");
        boutiques.creer(b, A);
        verifier("Création et persistance", boutiques.consulter(b.getId(), A).getPatente().equals("TEST-0001"));
        refuser("Patente dupliquée", "déjà utilisée", () -> boutiques.creer(boutique("X", "TEST-0001", "Salé"), B));
        verifier("Rollback : la copie n'est pas enregistrée", boutiques.rechercher(B, null, null, null).isEmpty());

        Boutique saisie = boutique("Atlas Modifié", "TEST-0001", "Rabat");
        saisie.setId(b.getId());
        boutiques.modifier(saisie, A);
        Boutique relue = boutiques.consulter(b.getId(), A);
        verifier("Modification", relue.getNom().equals("Atlas Modifié") && relue.estActive()
                && relue.getDateCreation() != null);

        boutiques.creer(boutique("Zed", "TEST-0002", "Tanger"), A);
        verifier("Recherche par nom", boutiques.rechercher(A, "ATLAS", null, null).size() == 1);
        verifier("Recherche par ville", boutiques.rechercher(A, "", "tanger", null).size() == 1);
        verifier("Tri par nom", boutiques.rechercher(A, null, null, null).stream()
                .map(Boutique::getNom).toList().equals(List.of("Atlas Modifié", "Zed")));

        boutiques.changerStatut(b.getId(), A);
        verifier("Suppression logique : absente du public", !visible("Atlas Modifié")
                && boutiques.compterParStatut(A).get(StatutBoutique.INACTIVE) == 1);
        boutiques.changerStatut(b.getId(), A);
        verifier("Réactivation : visible de nouveau", visible("Atlas Modifié"));

        refuser("Consultation par un autre propriétaire", "appartient pas", () -> boutiques.consulter(b.getId(), B));
        refuser("Modification par un autre propriétaire", "appartient pas", () -> boutiques.modifier(saisie, B));
        refuser("Suppression par un autre propriétaire", "appartient pas", () -> boutiques.supprimer(b.getId(), B));
        refuser("Nom vide", "obligatoire", () -> boutiques.creer(boutique(" ", "TEST-0009", "Rabat"), A));
    }

    private static void testerDemandes() {
        Long id = boutiques.rechercher(A, "Atlas", null, null).get(0).getId();
        integration.envoyer(demande("a@example.com"), id);
        integration.envoyer(demande("b@example.com"), id);
        verifier("Création des demandes", integration.compterParStatut(A).get(StatutDemande.EN_ATTENTE) == 2);
        refuser("Double demande en attente", "déjà une demande", () -> integration.envoyer(demande("A@example.com"), id));

        List<DemandeIntegration> demandes = integration.lister(A, StatutDemande.EN_ATTENTE);
        Long premiere = demandes.get(0).getId();
        Long seconde = demandes.get(1).getId();
        refuser("Traitement par un autre propriétaire", "ne vous concerne pas", () -> integration.accepter(premiere, B));
        integration.accepter(premiere, A);
        integration.refuser(seconde, A, "Équipe complète");
        verifier("Acceptation", integration.lister(A, StatutDemande.ACCEPTEE).size() == 1);
        DemandeIntegration refusee = integration.lister(A, StatutDemande.REFUSEE).get(0);
        verifier("Refus avec motif", refusee.getMotifRefus().equals("Équipe complète")
                && refusee.getDateTraitement() != null);
        refuser("Demande déjà traitée", "déjà été traitée", () -> integration.refuser(premiere, A, "Non"));

        refuser("Suppression avec historique", "historique", () -> boutiques.supprimer(id, A));
        boutiques.changerStatut(id, A);
        refuser("Demande à une boutique inactive", "n'accepte pas", () -> integration.envoyer(demande("c@example.com"), id));
        boutiques.supprimer(boutiques.rechercher(A, "Zed", null, null).get(0).getId(), A);
        verifier("Suppression sans historique", boutiques.rechercher(A, "Zed", null, null).isEmpty());
    }

    // ------------------------------------------------------------ Outils

    private static boolean visible(String nom) {
        return boutiques.rechercherPubliques(null, null).stream().anyMatch(b -> b.getNom().equals(nom));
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
        Boutique b = new Boutique();
        b.setNom(nom);
        b.setPatente(patente);
        b.setAdresse("1 rue du Test");
        b.setVille(ville);
        b.setTelephone("06 12 34 56 78");
        b.setEmail("test@example.com");
        return b;
    }

    private static DemandeIntegration demande(String email) {
        DemandeIntegration d = new DemandeIntegration();
        d.setNomCandidat("Test");
        d.setPrenomCandidat("Candidat");
        d.setEmail(email);
        d.setTelephone("0612345678");
        d.setSpecialite("Écrans");
        d.setMessage("Bonjour");
        return d;
    }

    private static void nettoyer() {
        DemandeIntegrationDAO demandeDAO = new DemandeIntegrationDAOImpl();
        BoutiqueDAO boutiqueDAO = new BoutiqueDAOImpl();
        for (long proprietaire : new long[] {A, B}) {
            demandeDAO.findByProprietaire(proprietaire).forEach(demandeDAO::delete);
            boutiqueDAO.findByProprietaire(proprietaire).forEach(boutiqueDAO::delete);
        }
    }
}
