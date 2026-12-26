package presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

import service.ServiceException;

/** Fenêtre principale du module : un onglet par écran. */
public class MainBoutique extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Propriétaire fictif du script SQL 03, en attendant la connexion de Mehdi. */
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

    public MainBoutique(long proprietaireId) {
        super("Gestion des boutiques");
        ListeBoutiques boutiques = new ListeBoutiques(proprietaireId);
        ListeDemandes demandes = new ListeDemandes(proprietaireId);
        RechercheBoutique recherche = new RechercheBoutique();

        JTabbedPane onglets = new JTabbedPane();
        onglets.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        onglets.addTab("Mes boutiques", boutiques);
        onglets.addTab("Demandes reçues", demandes);
        onglets.addTab("Recherche publique", recherche);
        // Recharge les données à chaque changement d'onglet.
        onglets.addChangeListener(e -> {
            if (onglets.getSelectedComponent() == boutiques) {
                boutiques.actualiser();
            } else if (onglets.getSelectedComponent() == demandes) {
                demandes.actualiser();
            } else {
                recherche.actualiser();
            }
        });

        JLabel titre = new JLabel("Plateforme de gestion des réparations");
        titre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titre.setForeground(Color.WHITE);
        titre.setBackground(new Color(0x1E3A8A));
        titre.setOpaque(true);
        titre.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        add(titre, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setLocationRelativeTo(null);
        boutiques.actualiser();
    }

    // ------------------------------------------------------------ Outils des écrans

    /** Exécute une action et affiche un message clair si elle échoue. */
    static boolean executer(Component ecran, Runnable action) {
        try {
            action.run();
            return true;
        } catch (ServiceException e) { // Erreur prévue : règle métier ou saisie
            JOptionPane.showMessageDialog(ecran, e.getMessage(), "Opération impossible", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) { // Panne : MySQL arrêté, tables absentes...
            e.printStackTrace();
            JOptionPane.showMessageDialog(ecran, "Erreur de base de données. Vérifiez que MySQL est démarré,\n"
                    + "que les scripts sql sont importés et que config/db.properties est correct.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    static boolean confirmer(Component ecran, String question) {
        return JOptionPane.showConfirmDialog(ecran, question, "Confirmation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Tableau en lecture seule. */
    static JTable creerTable(String... colonnes) {
        JTable table = new JTable(new DefaultTableModel(colonnes, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Un candidat ne peut pas modifier l'affichage en écrivant du HTML dans son nom.
        ((JComponent) table.getDefaultRenderer(Object.class)).putClientProperty("html.disable", true);
        return table;
    }
}
