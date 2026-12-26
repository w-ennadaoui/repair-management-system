package service;

/** Contrôles de saisie communs aux deux services. */
final class Validation {

    private Validation() {
    }

    static String obligatoire(String valeur, String champ, int longueurMax) {
        if (valeur == null || valeur.isBlank()) {
            throw new ServiceException("Le champ « " + champ + " » est obligatoire.");
        }
        if (valeur.strip().length() > longueurMax) {
            throw new ServiceException("Le champ « " + champ + " » ne doit pas dépasser "
                    + longueurMax + " caractères.");
        }
        return valeur.strip();
    }

    static String email(String valeur) {
        String email = obligatoire(valeur, "Email", 150).toLowerCase();
        if (!email.matches("[\\w.%+-]+@[\\w-]+(\\.[\\w-]+)*\\.[a-z]{2,}")) {
            throw new ServiceException("L'adresse email n'est pas valide. Exemple : nom@domaine.ma");
        }
        return email;
    }

    static String telephone(String valeur) {
        String numero = obligatoire(valeur, "Téléphone", 20).replaceAll("[ .-]", "");
        if (!numero.matches("0[5-8][0-9]{8}")) {
            throw new ServiceException("Le numéro de téléphone n'est pas valide. Exemple : 0612345678");
        }
        return numero;
    }
}
