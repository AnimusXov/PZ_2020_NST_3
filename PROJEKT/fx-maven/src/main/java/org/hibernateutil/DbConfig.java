package org.hibernateutil;

import java.util.Properties;
import java.util.function.UnaryOperator;

/**
 * Resolves the database connection settings.
 * <p>
 * Each setting is read from a JVM system property first, then from an
 * environment variable, and finally falls back to a default value:
 * <ul>
 *     <li>{@code db.url} / {@code DB_URL} - default {@value #DEFAULT_URL}</li>
 *     <li>{@code db.username} / {@code DB_USERNAME} - default {@value #DEFAULT_USERNAME}</li>
 *     <li>{@code db.password} / {@code DB_PASSWORD} - default: empty</li>
 * </ul>
 * Credentials are intentionally not stored in {@code hibernate.cfg.xml}.
 */
public final class DbConfig {

    public static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/Firma";
    public static final String DEFAULT_USERNAME = "postgres";
    public static final String DEFAULT_PASSWORD = "";

    private final String url;
    private final String username;
    private final String password;

    DbConfig(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /** Reads the configuration from system properties and environment variables. */
    public static DbConfig fromEnvironment() {
        return resolve(System::getProperty, System::getenv);
    }

    static DbConfig resolve(UnaryOperator<String> systemProperties, UnaryOperator<String> environment) {
        return new DbConfig(
                pick(systemProperties.apply("db.url"), environment.apply("DB_URL"), DEFAULT_URL),
                pick(systemProperties.apply("db.username"), environment.apply("DB_USERNAME"), DEFAULT_USERNAME),
                pick(systemProperties.apply("db.password"), environment.apply("DB_PASSWORD"), DEFAULT_PASSWORD));
    }

    private static String pick(String first, String second, String fallback) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        if (second != null && !second.isBlank()) {
            return second;
        }
        return fallback;
    }

    /** Hibernate connection properties for this configuration. */
    public Properties toHibernateProperties() {
        Properties properties = new Properties();
        properties.setProperty("hibernate.connection.url", url);
        properties.setProperty("hibernate.connection.username", username);
        properties.setProperty("hibernate.connection.password", password);
        return properties;
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
