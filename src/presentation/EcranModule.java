package presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;

import service.ServiceException;

/**
 * Classe mère des écrans : un titre, des statistiques et des filtres en haut,
 * un tableau au milieu, des boutons en bas. Chaque écran définit sa propre façon de s'actualiser.
 */
public abstract class EcranModule extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    protected final JPanel statistiques = new JPanel(new GridLayout(1, 0, 14, 0));
    protected final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    protected final DefaultTableModel modele;
    protected final JTable table;

    /**
     * @param titre       titre affiché en haut de l'écran
     * @param description phrase affichée sous le titre
     */
    protected EcranModule(String titre, String description, String... colonnes) {
        super(new BorderLayout(0, 16));
        modele = new DefaultTableModel(colonnes, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        table = new JTable(modele);
        table.setFont(table.getFont().deriveFont(14f));
        table.setRowHeight(42);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new RenduCellule());
        Theme.style(table.getTableHeader(), "font: bold");
        ((JLabel) table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane defilement = new JScrollPane(table);
        defilement.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        defilement.setBackground(Theme.surface);
        JPanel carte = new JPanel(new BorderLayout());
        carte.setBackground(Theme.surface);
        carte.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        Theme.style(carte, "arc: 16");
        carte.add(defilement);

        setBackground(Theme.fond);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        add(creerEntete(titre, description), BorderLayout.NORTH);
        add(carte, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    private JPanel creerEntete(String titre, String description) {
        JPanel titres = new JPanel(new GridLayout(0, 1, 0, 2));
        titres.add(Theme.texte(titre, Font.BOLD, 24f, Theme.texte));
        titres.add(Theme.texte(description, Font.PLAIN, 14f, Theme.texteDiscret));
        titres.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        statistiques.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        statistiques.setVisible(false); // affiché dès qu'une carte est ajoutée

        JPanel entete = new JPanel();
        entete.setLayout(new BoxLayout(entete, BoxLayout.Y_AXIS));
        for (JPanel partie : new JPanel[] {titres, statistiques, filtres}) {
            partie.setOpaque(false);
            entete.add(partie);
        }
        entete.setOpaque(false);
        actions.setOpaque(false);
        // Compense la marge du FlowLayout, pour aligner les filtres et les boutons avec le tableau.
        filtres.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));
        actions.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, -8));
        return entete;
    }

    /** Largeurs relatives des colonnes, dans l'ordre. */
    protected void largeurs(int... valeurs) {
        for (int i = 0; i < valeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(valeurs[i]);
        }
    }

    protected CarteStatistique ajouterStatistique(String libelle, Color couleur) {
        CarteStatistique carte = new CarteStatistique(libelle, couleur);
        statistiques.add(carte);
        statistiques.setVisible(true);
        return carte;
    }

    /** Ajoute un champ de recherche avec un texte indicatif. La touche Entrée lance la recherche. */
    protected JTextField ajouterRecherche(String indication) {
        JTextField champ = new JTextField(15);
        champ.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, indication);
        champ.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        champ.getAccessibleContext().setAccessibleName(indication);
        Theme.style(champ, "margin: 5,8,5,8");
        champ.addActionListener(e -> actualiser());
        filtres.add(champ);
        return champ;
    }

    /** Recharge les données depuis MySQL. */
    public abstract void actualiser();

    protected JButton bouton(String texte, Runnable action) {
        JButton bouton = new JButton(texte);
        Theme.style(bouton, "margin: 6,14,6,14");
        bouton.addActionListener(e -> action.run());
        return bouton;
    }

    /** Bouton coloré, réservé à l'action la plus importante de l'écran. */
    protected JButton boutonPrincipal(String texte, Runnable action) {
        JButton bouton = bouton(texte, action);
        Theme.style(bouton, "margin: 6,16,6,16; background: #0f766e; foreground: #ffffff; borderWidth: 0;"
                + "font: bold; hoverBackground: #0c5f59; pressedBackground: #0a4f4a; focusedBackground: #0f766e");
        return bouton;
    }

    /** Bouton rouge, pour une suppression ou un refus. */
    protected JButton boutonDanger(String texte, Runnable action) {
        JButton bouton = bouton(texte, action);
        bouton.setForeground(Theme.rouge);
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
