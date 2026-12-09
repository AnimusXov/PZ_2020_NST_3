package org.hibernateutil;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DbConfigTest {

    @Test
    void defaultsWhenNothingIsConfigured() {
        DbConfig config = DbConfig.resolve(key -> null, key -> null);
        assertEquals(DbConfig.DEFAULT_URL, config.getUrl());
        assertEquals("postgres", config.getUsername());
        assertEquals("", config.getPassword());
    }

    @Test
    void environmentVariablesAreUsed() {
        Map<String, String> env = Map.of(
                "DB_URL", "jdbc:postgresql://db:5432/Firma",
                "DB_USERNAME", "firma",
                "DB_PASSWORD", "s3cret");
        DbConfig config = DbConfig.resolve(key -> null, env::get);
        assertEquals("jdbc:postgresql://db:5432/Firma", config.getUrl());
        assertEquals("firma", config.getUsername());
        assertEquals("s3cret", config.getPassword());
    }

    @Test
    void systemPropertiesWinOverEnvironment() {
        Map<String, String> props = Map.of("db.password", "fromProperty", "db.url", " ");
        Map<String, String> env = Map.of("DB_PASSWORD", "fromEnv", "DB_URL", "jdbc:postgresql://env/Firma");
        DbConfig config = DbConfig.resolve(props::get, env::get);
        assertEquals("fromProperty", config.getPassword());
        // blank values are ignored
        assertEquals("jdbc:postgresql://env/Firma", config.getUrl());
    }

    @Test
    void hibernateProperties() {
        Properties properties = DbConfig.resolve(key -> null, Map.of("DB_PASSWORD", "pw")::get)
                .toHibernateProperties();
        assertEquals(DbConfig.DEFAULT_URL, properties.getProperty("hibernate.connection.url"));
        assertEquals("postgres", properties.getProperty("hibernate.connection.username"));
        assertEquals("pw", properties.getProperty("hibernate.connection.password"));
    }
}
