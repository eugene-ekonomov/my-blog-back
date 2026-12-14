package ru.ekonomov.blogback.repository;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

@SpringBootTest
@ImportTestcontainers(PostgresTestcontainer.class)
public abstract class AbstractIntegrationTest {
}
