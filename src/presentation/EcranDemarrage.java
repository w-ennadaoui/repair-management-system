package presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;

/** Petite fenêtre affichée pendant la connexion à MySQL. */
public class EcranDemarrage extends JWindow {

    private static final long serialVersionUID = 1L;

    public EcranDemarrage() {
        JPanel textes = new JPanel(new GridLayout(0, 1, 0, 2));
        textes.setOpaque(false);
        textes.add(Theme.texte("Gestion des réparations", Font.BOLD, 22f, Color.WHITE));
        textes.add(Theme.texte("Connexion à la base de données…", Font.PLAIN, 14f, Theme.MENU_DISCRET));

        JProgressBar progression = new JProgressBar();
        progression.setIndeterminate(true);
        progression.setForeground(new Color(0x2DD4BF));
        progression.setBackground(new Color(0x17464A));

        JPanel contenu = new JPanel(new BorderLayout(20, 28));
        contenu.setBackground(Theme.MENU);
        contenu.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));
        contenu.add(new JLabel(new Icone(Icone.Forme.OUTIL, 60, Color.WHITE, Theme.ACCENT)), BorderLayout.WEST);
        contenu.add(textes, BorderLayout.CENTER);
        contenu.add(progression, BorderLayout.SOUTH);

        setContentPane(contenu);
        pack();
        setSize(Math.max(getWidth(), 460), getHeight());
        setLocationRelativeTo(null);
    }
}
