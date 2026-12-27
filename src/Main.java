import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import presentation.EcranDemarrage;
import presentation.MainBoutique;
import presentation.Theme;
import service.BoutiqueService;

/** Point d'entrée de l'application. */
public class Main {

    /** L'unique propriétaire, à qui appartiennent toutes les boutiques. Fictif (script sql/03), en attendant l'écran de connexion de Mehdi. */
    private static final long PROPRIETAIRE_UNIQUE = 9001;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.installer();
            EcranDemarrage demarrage = new EcranDemarrage();
            demarrage.setVisible(true);
            // La première requête démarre Hibernate : on la fait en arrière-plan pour ne pas figer l'écran.
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    new BoutiqueService().rechercherActives("", "");
                    return null;
                }

                @Override
                protected void done() {
                    demarrage.dispose();
                    // Si la connexion a échoué, l'écran d'accueil affiche lui-même le message d'erreur.
                    new MainBoutique(PROPRIETAIRE_UNIQUE).setVisible(true);
                }
            }.execute();
        });
    }
}
