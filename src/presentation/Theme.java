package presentation;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map;
import java.util.prefs.Preferences;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import dao.entities.StatutBoutique;
import dao.entities.StatutDemande;

/** Couleurs et styles de l'application, réunis au même endroit. */
public final class Theme {

    public static final Color ACCENT = new Color(0x0F766E);
    public static final Color MENU = new Color(0x0C2B2E);
    public static final Color MENU_TEXTE = new Color(0xDCEBEA);
    public static final Color MENU_DISCRET = new Color(0x8FB0AF);

    // Couleurs qui dépendent du mode clair ou sombre : voir choisirCouleurs.
    public static Color fond;
    public static Color surface;
    public static Color texte;
    public static Color texteDiscret;
    public static Color vert;
    public static Color orange;
    public static Color rouge;

    /** Mémorise le choix de l'utilisateur entre deux lancements. */
    private static final Preferences PREFERENCES = Preferences.userRoot().node("gestion-reparations");
    private static final String CLE_SOMBRE = "modeSombre";

    private static boolean sombre;

    private Theme() {
    }

    /** À appeler une seule fois, avant de créer la première fenêtre. */
    public static void installer() {
        appliquer(PREFERENCES.getBoolean(CLE_SOMBRE, false));
    }

    /** Passe du mode clair au mode sombre, ou l'inverse. Les fenêtres ouvertes sont à recréer. */
    public static void basculer() {
        appliquer(!sombre);
        PREFERENCES.putBoolean(CLE_SOMBRE, sombre);
    }

    public static boolean estSombre() {
        return sombre;
    }

    private static void choisirCouleurs() {
        fond = new Color(sombre ? 0x101B1D : 0xF1F5F5);
        surface = new Color(sombre ? 0x1A282B : 0xFFFFFF);
        texte = new Color(sombre ? 0xE4EDED : 0x16292B);
        texteDiscret = new Color(sombre ? 0x9DB1B2 : 0x56696B);
        vert = new Color(sombre ? 0x5FD39A : 0x15703F);
        orange = new Color(sombre ? 0xF2B45C : 0x9A5200);
        rouge = new Color(sombre ? 0xFF8A80 : 0xB3261E);
    }

    private static void appliquer(boolean modeSombre) {
        sombre = modeSombre;
        choisirCouleurs();
        if (sombre) {
            FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#14a096", "@foreground", hexa(texte),
                    "@background", "#1f2f32"));
            FlatDarkLaf.setup();
        } else {
            FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", hexa(ACCENT), "@foreground", hexa(texte)));
            FlatLightLaf.setup();
        }
        UIManager.put("OptionPane.okButtonText", "Valider");
        UIManager.put("OptionPane.cancelButtonText", "Annuler");
        UIManager.put("OptionPane.yesButtonText", "Oui");
        UIManager.put("OptionPane.noButtonText", "Non");
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", new Color(sombre ? 0x2A3B3E : 0xE8EEEE));
        UIManager.put("Table.selectionBackground", new Color(sombre ? 0x1D4A4A : 0xD5EDEA));
        UIManager.put("Table.selectionForeground", texte);
        UIManager.put("Table.selectionInactiveBackground", new Color(sombre ? 0x24403F : 0xE3EFEE));
        UIManager.put("Table.selectionInactiveForeground", texte);
        UIManager.put("Table.background", surface);
        UIManager.put("TableHeader.background", surface);
        UIManager.put("TableHeader.foreground", texteDiscret);
        UIManager.put("TableHeader.height", 40);
        UIManager.put("TableHeader.cellMargins", new Insets(0, 14, 0, 14));
        UIManager.put("TableHeader.separatorColor", surface);
    }

    /** Couleur associée à un statut, ou null si la valeur n'est pas un statut. */
    public static Color couleurStatut(Object valeur) {
        if (valeur == StatutBoutique.ACTIVE || valeur == StatutDemande.ACCEPTEE) {
            return vert;
        }
        if (valeur == StatutDemande.EN_ATTENTE) {
            return orange;
        }
        if (valeur == StatutDemande.REFUSEE) {
            return rouge;
        }
        return valeur == StatutBoutique.INACTIVE ? texteDiscret : null;
    }

    public static JLabel texte(String contenu, int style, float taille, Color couleur) {
        JLabel label = new JLabel(contenu);
        label.setFont(label.getFont().deriveFont(style, taille));
        label.setForeground(couleur);
        return label;
    }

    /** Étiquette placée au-dessus d'un champ de formulaire. */
    public static JLabel etiquette(String contenu) {
        return texte(contenu, Font.BOLD, 12f, texteDiscret);
    }

    /** Applique un style FlatLaf, par exemple "arc: 16". */
    public static void style(JComponent composant, String style) {
        composant.putClientProperty(FlatClientProperties.STYLE, style);
    }

    public static String hexa(Color couleur) {
        return String.format("#%06x", couleur.getRGB() & 0xFFFFFF);
    }
}
