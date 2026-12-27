package presentation;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JPanel;
import javax.swing.JTextField;

import dao.entities.Boutique;

/** Champs de saisie d'une boutique, pour la création et la modification. */
public class FormulaireBoutique extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField nom = new JTextField(20);
    private final JTextField patente = new JTextField();
    private final JTextField adresse = new JTextField();
    private final JTextField ville = new JTextField();
    private final JTextField telephone = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField description = new JTextField();
    private Long id;

    /** @param boutique boutique à modifier, ou null pour une création */
    public FormulaireBoutique(Boutique boutique) {
        super(new GridLayout(0, 2, 16, 12));
        ajouter("Nom *", nom);
        ajouter("Patente *", patente);
        ajouter("Adresse *", adresse);
        ajouter("Ville *", ville);
        ajouter("Téléphone *", telephone);
        ajouter("Email *", email);
        ajouter("Description", description);
        if (boutique != null) {
            id = boutique.getId();
            nom.setText(boutique.getNom());
            patente.setText(boutique.getPatente());
            adresse.setText(boutique.getAdresse());
            ville.setText(boutique.getVille());
            telephone.setText(boutique.getTelephone());
            email.setText(boutique.getEmail());
            description.setText(boutique.getDescription());
        }
    }

    /** Construit une boutique avec les valeurs saisies. Le service les vérifie. */
    public Boutique lire() {
        return Boutique.builder()
                .id(id)
                .nom(nom.getText())
                .patente(patente.getText())
                .adresse(adresse.getText())
                .ville(ville.getText())
                .telephone(telephone.getText())
                .email(email.getText())
                .description(description.getText())
                .build();
    }

    private void ajouter(String texte, JTextField champ) {
        JPanel bloc = new JPanel(new BorderLayout(0, 4)); // étiquette au-dessus du champ
        bloc.add(Theme.etiquette(texte), BorderLayout.NORTH);
        bloc.add(champ, BorderLayout.CENTER);
        Theme.style(champ, "margin: 5,8,5,8");
        add(bloc);
    }
}
