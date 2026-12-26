import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import presentation.MainBoutique;

/** Point d'entrée de l'application. */
public class Main {

    /** Propriétaire fictif du script sql/03, en attendant l'écran de connexion de Mehdi. */
    private static final long PROPRIETAIRE_DEMO = 9001;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Apparence par défaut utilisée");
            }
            new MainBoutique(PROPRIETAIRE_DEMO).setVisible(true);
        });
    }
}
