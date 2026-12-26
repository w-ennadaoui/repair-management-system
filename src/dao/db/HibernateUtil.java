package dao.db;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/** Crée l'unique SessionFactory de l'application, partagée par tous les DAO. */
public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            Configuration configuration = new Configuration().configure(); // Lit hibernate.cfg.xml
            configuration.setProperty("hibernate.connection.url", lire("REPAIR_DB_URL", "db.url"));
            configuration.setProperty("hibernate.connection.username", lire("REPAIR_DB_USER", "db.user"));
            configuration.setProperty("hibernate.connection.password", lire("REPAIR_DB_PASSWORD", "db.password"));
            sessionFactory = configuration.buildSessionFactory();
        }
        return sessionFactory;
    }

    /** Lit une variable d'environnement (utile pour les tests), sinon config/db.properties. */
    private static String lire(String variable, String cle) {
        if (System.getenv(variable) != null) {
            return System.getenv(variable);
        }
        Properties fichier = new Properties();
        try (Reader lecteur = Files.newBufferedReader(Path.of("config", "db.properties"))) {
            fichier.load(lecteur);
        } catch (IOException e) {
            throw new IllegalStateException("Fichier config/db.properties introuvable.", e);
        }
        return fichier.getProperty(cle, "");
    }
}
