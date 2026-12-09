package ru.ekonomov.blogback.controller;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import ru.ekonomov.blogback.repository.AbstractIntegrationTest;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractWebTest extends AbstractIntegrationTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    MockMvc mockMvc;

    @BeforeEach
    public void beforeEach() {
        jdbcTemplate.update("truncate posts, comments restart identity cascade");
    }
}
