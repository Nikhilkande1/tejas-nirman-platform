package com.tejasnirman;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;

@SpringBootTest
@ActiveProfiles("test")
public abstract class PostgresTestBase {
    private static final PostgreSQLContainer<?> TESTCONTAINER;
    private static final EmbeddedPostgres EMBEDDED_POSTGRES;
    private static final String JDBC_URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        boolean dockerAvailable = false;
        try {
            dockerAvailable = DockerClientFactory.instance().isDockerAvailable();
        } catch (Throwable ignored) {
            dockerAvailable = false;
        }

        if (dockerAvailable) {
            TESTCONTAINER = new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("tejas_nirman_test")
                    .withUsername("tejas_test")
                    .withPassword("tejas_test_pw");
            TESTCONTAINER.start();
            EMBEDDED_POSTGRES = null;
            JDBC_URL = TESTCONTAINER.getJdbcUrl();
            USERNAME = TESTCONTAINER.getUsername();
            PASSWORD = TESTCONTAINER.getPassword();
        } else {
            TESTCONTAINER = null;
            try {
                EMBEDDED_POSTGRES = EmbeddedPostgres.builder().start();
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to start EmbeddedPostgres fallback", ex);
            }
            JDBC_URL = EMBEDDED_POSTGRES.getJdbcUrl("postgres", "postgres");
            USERNAME = "postgres";
            PASSWORD = "postgres";
        }
    }

    @DynamicPropertySource
    static void registerDatasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> JDBC_URL);
        registry.add("spring.datasource.username", () -> USERNAME);
        registry.add("spring.datasource.password", () -> PASSWORD);
    }
}
