package presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;

/** Fenêtre du module : un onglet par écran. */
public class MainBoutique extends JFrame {

    private static final long serialVersionUID = 1L;

    /** @param proprietaireId identifiant du propriétaire connecté */
    public MainBoutique(long proprietaireId) {
        super("Gestion des boutiques");
        JTabbedPane onglets = new JTabbedPane();
        onglets.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        onglets.addTab("Mes boutiques", new ListeBoutiques(proprietaireId));
        onglets.addTab("Demandes reçues", new ListeDemandes(proprietaireId));
        onglets.addTab("Espace candidat", new RechercheBoutique());
        // Polymorphisme : chaque écran s'actualise à sa façon quand on l'ouvre.
        onglets.addChangeListener(e -> ((EcranModule) onglets.getSelectedComponent()).actualiser());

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
        ((EcranModule) onglets.getSelectedComponent()).actualiser();
    }
}
