package ru.ekonomov.blogback.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.ekonomov.blogback.model.dto.CommentResponse;
import ru.ekonomov.blogback.model.dto.PostResponse;
import ru.ekonomov.blogback.repository.AbstractIntegrationTest;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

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

    protected static PostResponse getPostResponse(MvcResult posted) throws JsonProcessingException, UnsupportedEncodingException {
        var body = posted.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return new ObjectMapper().readValue(body, PostResponse.class);
    }

    protected static CommentResponse getCommentResponse(MvcResult commented) throws JsonProcessingException, UnsupportedEncodingException {
        var body = commented.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return new ObjectMapper().readValue(body, CommentResponse.class);
    }

    protected long createPostAndGetPostId() throws Exception {
        var json = """
                  {
                      "title": "Название поста 1",
                      "text": "Текст поста в формате Markdown...",
                      "tags": ["tag_1", "tag_2"]
                  }
                """;
        var posted = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andReturn();

        return getPostResponse(posted).id();
    }

    protected long createCommentAndGetId(long postId, String text) throws Exception {
        var jsonComment = """
                  {
                    "text": "%s",
                    "postId": %s
                  }
                """.formatted(text, postId);

        var comment = mockMvc.perform(post("/api/posts/{id}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment))
                .andReturn();

        return getCommentResponse(comment).id();
    }
}
