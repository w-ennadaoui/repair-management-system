package presentation;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import dao.entities.DemandeIntegration;

/** Champs de saisie d'une demande d'intégration, remplis par un candidat sans compte. */
public class FormulaireDemande extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField nom = new JTextField(20);
    private final JTextField prenom = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField telephone = new JTextField();
    private final JTextField specialite = new JTextField();
    private final JSpinner experience = new JSpinner(new SpinnerNumberModel(0, 0, 60, 1));
    private final JTextArea message = new JTextArea(5, 30);

    public FormulaireDemande() {
        super(new BorderLayout(0, 12));
        JPanel champs = new JPanel(new GridLayout(0, 2, 16, 12));
        champs.add(bloc("Nom *", nom));
        champs.add(bloc("Prénom *", prenom));
        champs.add(bloc("Email *", email));
        champs.add(bloc("Téléphone *", telephone));
        champs.add(bloc("Spécialité *", specialite));
        champs.add(bloc("Années d'expérience", experience));
        message.setFont(nom.getFont());
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        add(champs, BorderLayout.NORTH);
        add(bloc("Message au propriétaire *", new JScrollPane(message)), BorderLayout.CENTER);
    }

    /** Place une étiquette au-dessus d'un champ. */
    private static JPanel bloc(String texte, JComponent champ) {
        JPanel bloc = new JPanel(new BorderLayout(0, 4));
        bloc.add(Theme.etiquette(texte), BorderLayout.NORTH);
        bloc.add(champ, BorderLayout.CENTER);
        return bloc;
    }

    /** Construit une demande avec les valeurs saisies. Le service les vérifie. */
    public DemandeIntegration lire() {
        return DemandeIntegration.builder()
                .nomCandidat(nom.getText())
                .prenomCandidat(prenom.getText())
                .email(email.getText())
                .telephone(telephone.getText())
                .specialite(specialite.getText())
                .anneesExperience((Integer) experience.getValue())
                .message(message.getText())
                .build();
    }
}
