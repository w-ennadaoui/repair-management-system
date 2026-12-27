package presentation;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Carte blanche qui affiche un nombre et son libellé. */
public class CarteStatistique extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel valeur;

    public CarteStatistique(String libelle, Color couleur) {
        super(new GridLayout(0, 1));
        valeur = Theme.texte("–", Font.BOLD, 26f, couleur);
        setBackground(Theme.surface);
        setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        Theme.style(this, "arc: 16");
        add(valeur);
        add(Theme.texte(libelle, Font.PLAIN, 13f, Theme.texteDiscret));
    }

    public void setValeur(long nombre) {
        valeur.setText(String.valueOf(nombre));
    }
}
