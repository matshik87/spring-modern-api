package com.modernapi.chpt04.config;

import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.MySQLContainer;

import java.util.stream.Stream;

public class AbstractDBConfig {
    private static final String MYSQL_IMAGE = "mysql:8.0.28";

    private static final MySQLContainer<?> mysqlContainer = new MySQLContainer<>(MYSQL_IMAGE)
            .withDatabaseName("ecomm")
            .withUsername("username")
            .withPassword("password")
            .withReuse(true);

    public static final class DBInitialization implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        static {
            mysqlContainer.start();
        }

        static Stream<String> dbProperties() {
            return Stream.of(
                    "spring.datasource.url=" + mysqlContainer.getJdbcUrl(),
                    "spring.datasource.username=" + mysqlContainer.getUsername(),
                    "spring.datasource.password=" + mysqlContainer.getPassword(),
                    "spring.datasource.name=" + mysqlContainer.getDatabaseName());
        }

        @Override
        public void initialize(ConfigurableApplicationContext applicationContext) {
            TestPropertyValues.of(dbProperties())
                    .applyTo(applicationContext.getEnvironment());
        }
    }
}
