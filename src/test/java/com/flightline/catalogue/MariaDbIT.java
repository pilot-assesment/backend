package com.flightline.catalogue;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MariaDBContainer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "RUN_DOCKER_TESTS", matches = "true")
class MariaDbIT extends CatalogueDatabaseAssertions {
    static MariaDBContainer<?> database = new MariaDBContainer<>("mariadb:11.4").withDatabaseName("flightline_test");
    @DynamicPropertySource static void properties(DynamicPropertyRegistry registry) {
        database.start();
        registry.add("spring.datasource.url", database::getJdbcUrl);
        registry.add("spring.datasource.username", database::getUsername);
        registry.add("spring.datasource.password", database::getPassword);
    }
    @AfterAll static void stopDatabase() { database.stop(); }
}
