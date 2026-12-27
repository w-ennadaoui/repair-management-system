package presentation;

import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/** Affiche les cellules du tableau. Les statuts apparaissent dans une pastille colorée. */
public class RenduCellule extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private Color couleur; // null = cellule normale

    public RenduCellule() {
        // Un candidat ne peut pas modifier l'affichage en écrivant du HTML dans son nom.
        putClientProperty("html.disable", true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
            boolean focus, int ligne, int colonne) {
        super.getTableCellRendererComponent(table, valeur, selection, false, ligne, colonne);
        setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        couleur = Theme.couleurStatut(valeur);
        return this;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (couleur == null) {
            super.paintComponent(graphics);
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (isOpaque()) { // ligne sélectionnée
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        FontMetrics mesures = g.getFontMetrics(getFont());
        int hauteur = mesures.getHeight() + 6;
        int y = (getHeight() - hauteur) / 2;
        g.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), Theme.estSombre() ? 45 : 28));
        g.fillRoundRect(10, y, mesures.stringWidth(getText()) + 22, hauteur, hauteur, hauteur);
        g.setColor(couleur);
        g.setFont(getFont());
        g.drawString(getText(), 21, y + 3 + mesures.getAscent());
        g.dispose();
    }
}
