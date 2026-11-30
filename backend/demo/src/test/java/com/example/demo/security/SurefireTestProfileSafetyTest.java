package com.example.demo.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Profiles;
import org.springframework.test.context.ContextConfiguration;

/** Verifies the Surefire profile guard without allowing a fallback to the default datasource. */
@SpringBootTest
@ContextConfiguration(initializers = SurefireTestProfileSafetyTest.RequireTestProfile.class)
class SurefireTestProfileSafetyTest {

    @Autowired DataSource dataSource;

    @Test
    void shouldLoadTestProfileAndUseOnlyTheIsolatedDatabase() throws SQLException {
        try (var connection = dataSource.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:chohoi-test"),
                    "Surefire must activate the isolated test datasource");
        }
    }

    static class RequireTestProfile implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext context) {
            if (!context.getEnvironment().acceptsProfiles(Profiles.of("test"))) {
                throw new IllegalStateException("Surefire must activate the test profile before context startup.");
            }
        }
    }
}
