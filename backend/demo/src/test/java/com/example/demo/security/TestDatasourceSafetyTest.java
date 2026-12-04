package com.example.demo.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.sql.SQLException;

@SpringBootTest
@ActiveProfiles("test")
class TestDatasourceSafetyTest {

    @Autowired DataSource dataSource;

    @Test
    void shouldUseOnlyTheIsolatedInMemoryTestDatabase() throws SQLException {
        String url;
        try (var connection = dataSource.getConnection()) {
            url = connection.getMetaData().getURL();
        }
        assertTrue(url.startsWith("jdbc:h2:mem:chohoi-test"),
                "Test profile must use the isolated in-memory H2 database");
        assertTrue(!url.contains("@") && !url.contains("cloud"),
                "Test datasource URL must not contain a remote host or cloud database");
    }
}
