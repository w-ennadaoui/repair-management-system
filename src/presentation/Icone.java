package presentation;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

import javax.swing.Icon;

/** Icônes dessinées en Java, sur une grille de 24 x 24 : aucun fichier image à fournir. */
public class Icone implements Icon {

    public enum Forme { BOUTIQUE, DEMANDES, CANDIDAT, OUTIL, LUNE, SOLEIL }

    private final Forme forme;
    private final int taille;
    private final Color couleur;
    private final Color fond;

    public Icone(Forme forme, int taille, Color couleur) {
        this(forme, taille, couleur, null);
    }

    /** @param fond couleur du carré arrondi placé derrière l'icône, ou null */
    public Icone(Forme forme, int taille, Color couleur, Color fond) {
        this.forme = forme;
        this.taille = taille;
        this.couleur = couleur;
        this.fond = fond;
    }

    @Override
    public void paintIcon(Component composant, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        if (fond != null) {
            g.setColor(fond);
            g.fill(new RoundRectangle2D.Double(0, 0, taille, taille, taille * 0.5, taille * 0.5));
            g.translate(taille * 0.2, taille * 0.2);
        }
        double echelle = taille * (fond == null ? 1 : 0.6) / 24;
        g.scale(echelle, echelle);
        g.setColor(couleur);
        g.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(tracer());
        g.dispose();
    }

    private Path2D tracer() {
        Path2D p = new Path2D.Double();
        switch (forme) {
        case BOUTIQUE -> {
            ligne(p, 3, 9, 5, 4, 19, 4, 21, 9, 3, 9);
            ligne(p, 5, 9, 5, 20, 19, 20, 19, 9);
            ligne(p, 10, 20, 10, 14, 14, 14, 14, 20);
        }
        case DEMANDES -> {
            ligne(p, 3, 13, 6, 5, 18, 5, 21, 13, 21, 19, 3, 19, 3, 13);
            ligne(p, 3, 13, 8, 13, 10, 16, 14, 16, 16, 13, 21, 13);
        }
        case CANDIDAT -> {
            p.append(new Ellipse2D.Double(8, 3.5, 8, 8), false);
            p.moveTo(4, 20.5);
            p.curveTo(4.5, 13.5, 19.5, 13.5, 20, 20.5);
        }
        case LUNE -> {
            p.moveTo(20.5, 13.5);
            p.curveTo(15, 16.5, 7.5, 11, 10.5, 3.5);
            p.curveTo(1.5, 5, 0.5, 17.5, 9.5, 20.5);
            p.curveTo(15, 22, 19.5, 18.5, 20.5, 13.5);
            p.closePath();
        }
        case SOLEIL -> {
            p.append(new Ellipse2D.Double(8, 8, 8, 8), false);
            for (int i = 0; i < 8; i++) { // huit rayons autour du disque
                double angle = i * Math.PI / 4;
                ligne(p, 12 + 7.5 * Math.cos(angle), 12 + 7.5 * Math.sin(angle),
                        12 + 10 * Math.cos(angle), 12 + 10 * Math.sin(angle));
            }
        }
        case OUTIL -> {
            p.moveTo(14.4, 7);
            p.lineTo(17, 9.6);
            p.lineTo(21.5, 5.5);
            p.curveTo(22.8, 9.5, 19.5, 14, 13.5, 13.5);
            p.lineTo(6.6, 20.4);
            p.curveTo(4.5, 22, 2, 19.5, 3.6, 17.4);
            p.lineTo(10.5, 10.5);
            p.curveTo(10, 4.5, 14.5, 1.2, 18.5, 2.5);
            p.closePath();
        }
        }
        return p;
    }

    private static void ligne(Path2D p, double... points) {
        p.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            p.lineTo(points[i], points[i + 1]);
        }
    }

    /** Convertit l'icône en image, pour la barre des tâches. */
    public BufferedImage enImage() {
        BufferedImage image = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics g = image.getGraphics();
        paintIcon(null, g, 0, 0);
        g.dispose();
        return image;
    }

    @Override
    public int getIconWidth() {
        return taille;
    }

    @Override
    public int getIconHeight() {
        return taille;
    }
}
