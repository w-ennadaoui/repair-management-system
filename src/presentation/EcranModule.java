package presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import service.ServiceException;

/**
 * Classe mère des écrans : des filtres en haut, un tableau au milieu, des
 * boutons en bas. Chaque écran définit sa propre façon de s'actualiser.
 */
public abstract class EcranModule extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT));
    protected final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    protected final DefaultTableModel modele;
    protected final JTable table;

    protected EcranModule(String... colonnes) {
        super(new BorderLayout(8, 8));
        modele = new DefaultTableModel(colonnes, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        table = new JTable(modele);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Un candidat ne peut pas modifier l'affichage en écrivant du HTML dans son nom.
        ((JComponent) table.getDefaultRenderer(Object.class)).putClientProperty("html.disable", true);

        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(filtres, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    /** Recharge les données depuis MySQL. */
    public abstract void actualiser();

    protected JButton bouton(String texte, Runnable action) {
        JButton bouton = new JButton(texte);
        bouton.addActionListener(e -> action.run());
        return bouton;
    }

    /** Exécute une action et affiche un message clair si elle échoue. */
    protected boolean executer(Runnable action) {
        try {
            action.run();
            return true;
        } catch (ServiceException e) { // Erreur prévue : règle métier ou saisie
            JOptionPane.showMessageDialog(this, e.getMessage(), "Opération impossible", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) { // Panne : MySQL arrêté, tables absentes...
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur de base de données. Vérifiez que MySQL est démarré,\n"
                    + "que les scripts sql sont importés et que config/db.properties est correct.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    /** Affiche un formulaire et le rouvre avec les mêmes valeurs tant que la saisie est refusée. */
    protected boolean saisir(JPanel formulaire, String titre, Runnable enregistrement) {
        while (JOptionPane.showConfirmDialog(this, formulaire, titre,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (executer(enregistrement)) {
                return true;
            }
        }
        return false;
    }

    protected boolean confirmer(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Confirmation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    protected void informer(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
