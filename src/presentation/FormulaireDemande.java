package presentation;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JLabel;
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

    private final JTextField nom = new JTextField(24);
    private final JTextField prenom = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField telephone = new JTextField();
    private final JTextField specialite = new JTextField();
    private final JSpinner experience = new JSpinner(new SpinnerNumberModel(0, 0, 60, 1));
    private final JTextArea message = new JTextArea(5, 30);

    public FormulaireDemande() {
        super(new BorderLayout(8, 8));
        JPanel champs = new JPanel(new GridLayout(0, 2, 8, 8));
        champs.add(new JLabel("Nom *"));
        champs.add(nom);
        champs.add(new JLabel("Prénom *"));
        champs.add(prenom);
        champs.add(new JLabel("Email *"));
        champs.add(email);
        champs.add(new JLabel("Téléphone *"));
        champs.add(telephone);
        champs.add(new JLabel("Spécialité *"));
        champs.add(specialite);
        champs.add(new JLabel("Années d'expérience"));
        champs.add(experience);
        champs.add(new JLabel("Message au propriétaire *"));
        message.setFont(nom.getFont());
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        add(champs, BorderLayout.NORTH);
        add(new JScrollPane(message), BorderLayout.CENTER);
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
