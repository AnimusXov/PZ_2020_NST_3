package org.hibernateutil;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private HibernateUtil() {
    }

    /** Lazily initialised so that the database is only contacted when it is actually needed. */
    private static final class Holder {
        private static final SessionFactory SESSION_FACTORY = buildSessionFactory();
    }

    private static SessionFactory buildSessionFactory() {
        try {
            // hibernate.cfg.xml holds the mappings; connection settings come from the environment
            return new Configuration()
                    .configure()
                    .addProperties(DbConfig.fromEnvironment().toHibernateProperties())
                    .buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return Holder.SESSION_FACTORY;
    }

    public static void shutdown() {
        // Close caches and connection pools
        getSessionFactory().close();
    }
}
