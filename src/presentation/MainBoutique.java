package presentation;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.AbstractButton;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

/** Fenêtre du module : un menu à gauche, l'écran choisi à droite. */
public class MainBoutique extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cartes = new CardLayout();
    private final JPanel contenu = new JPanel(cartes);
    private final JPanel boutons = new JPanel(new GridLayout(0, 1, 0, 6));
    private final ButtonGroup groupe = new ButtonGroup();
    private final long proprietaireId;

    /** @param proprietaireId identifiant du propriétaire connecté */
    public MainBoutique(long proprietaireId) {
        super("Gestion des boutiques");
        this.proprietaireId = proprietaireId;
        EcranModule accueil = new ListeBoutiques(proprietaireId);
        ajouterSection("PROPRIÉTAIRE");
        ajouterEcran("Mes boutiques", Icone.Forme.BOUTIQUE, accueil);
        ajouterEcran("Demandes reçues", Icone.Forme.DEMANDES, new ListeDemandes(proprietaireId));
        ajouterSection("CANDIDAT (SANS COMPTE)");
        ajouterEcran("Espace candidat", Icone.Forme.CANDIDAT, new RechercheBoutique());
        groupe.getElements().nextElement().setSelected(true);

        add(creerMenu(), BorderLayout.WEST);
        add(contenu, BorderLayout.CENTER);
        setIconImages(List.of(logo(16).enImage(), logo(32).enImage(), logo(64).enImage()));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1020, 560));
        setLocationRelativeTo(null);
        accueil.actualiser();
    }

    /** Sépare dans le menu les écrans du propriétaire et ceux du candidat. */
    private void ajouterSection(String nom) {
        JLabel section = Theme.texte(nom, Font.BOLD, 11f, Theme.MENU_DISCRET);
        section.setVerticalAlignment(SwingConstants.BOTTOM);
        section.setBorder(BorderFactory.createEmptyBorder(0, 12, 4, 0));
        boutons.add(section);
    }

    private void ajouterEcran(String nom, Icone.Forme forme, EcranModule ecran) {
        contenu.add(ecran, nom);
        JToggleButton bouton = new JToggleButton(nom, new Icone(forme, 20, Theme.MENU_TEXTE));
        styliser(bouton, "; selectedBackground: #0f766e; selectedForeground: #ffffff");
        // Polymorphisme : chaque écran s'actualise à sa façon quand on l'ouvre.
        bouton.addActionListener(e -> {
            cartes.show(contenu, nom);
            ecran.actualiser();
        });
        groupe.add(bouton);
        boutons.add(bouton);
    }

    private static void styliser(AbstractButton bouton, String complement) {
        bouton.setHorizontalAlignment(SwingConstants.LEFT);
        bouton.setIconTextGap(12);
        bouton.setFont(bouton.getFont().deriveFont(14f));
        Theme.style(bouton, "arc: 12; borderWidth: 0; margin: 10,12,10,12; background: #0c2b2e;"
                + "foreground: #dcebea; hoverBackground: #143b3f; pressedBackground: #1b4d51" + complement);
    }

    private JButton creerBoutonMode() {
        JButton bouton = new JButton(Theme.estSombre() ? "Mode clair" : "Mode sombre",
                new Icone(Theme.estSombre() ? Icone.Forme.SOLEIL : Icone.Forme.LUNE, 20, Theme.MENU_TEXTE));
        styliser(bouton, "; focusedBackground: #0c2b2e");
        bouton.addActionListener(e -> changerMode());
        return bouton;
    }

    /** Recrée la fenêtre avec les nouvelles couleurs, au même endroit et sur le même écran. */
    private void changerMode() {
        Theme.basculer();
        MainBoutique fenetre = new MainBoutique(proprietaireId);
        fenetre.setBounds(getBounds());
        fenetre.setExtendedState(getExtendedState());
        List<AbstractButton> anciens = Collections.list(groupe.getElements());
        List<AbstractButton> nouveaux = Collections.list(fenetre.groupe.getElements());
        for (int i = 1; i < anciens.size(); i++) { // l'écran 0 est déjà affiché
            if (anciens.get(i).isSelected()) {
                nouveaux.get(i).doClick(0);
            }
        }
        fenetre.setVisible(true);
        dispose();
    }

    private JPanel creerMenu() {
        JLabel marque = Theme.texte("Réparations", Font.BOLD, 18f, Color.WHITE);
        marque.setIcon(logo(36));
        marque.setIconTextGap(12);
        marque.setBorder(BorderFactory.createEmptyBorder(0, 4, 8, 0));

        boutons.setOpaque(false);
        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(marque, BorderLayout.NORTH);
        haut.add(boutons, BorderLayout.CENTER);

        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(Theme.MENU);
        menu.setBorder(BorderFactory.createEmptyBorder(24, 14, 20, 14));
        menu.setPreferredSize(new Dimension(224, 0));
        menu.add(haut, BorderLayout.NORTH);
        menu.add(creerBoutonMode(), BorderLayout.SOUTH);
        return menu;
    }

    private static Icone logo(int taille) {
        return new Icone(Icone.Forme.OUTIL, taille, Color.WHITE, Theme.ACCENT);
    }
}
