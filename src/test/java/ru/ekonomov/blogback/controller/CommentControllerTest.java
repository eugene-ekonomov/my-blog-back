package ru.ekonomov.blogback.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class CommentControllerTest extends AbstractWebTest {

    @Test
    void create() throws Exception {
        var postId = createPostAndGetPostId();

        var jsonComment = """
                  {
                    "text": "Комментарий к посту",
                    "postId": %s
                  }
                """.formatted(postId);

        mockMvc.perform(post("/api/posts/{id}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.text").value("Комментарий к посту"));
    }

    @Test
    void createWithDifferentId() throws Exception {
        var postId = createPostAndGetPostId();

        var jsonComment = """
                  {
                    "text": "Комментарий к посту",
                    "postId": %s
                  }
                """.formatted(postId + 42);

        mockMvc.perform(post("/api/posts/{id}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithoutPostId() throws Exception {
        var postId = createPostAndGetPostId();

        var jsonComment = """
                  {
                    "text": "Комментарий к посту"
                  }
                """;

        mockMvc.perform(post("/api/posts/{id}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithWrongPostId() throws Exception {

        var jsonComment = """
                  {
                    "text": "Комментарий к посту",
                    "postId": %s
                  }
                """.formatted(7L);

        mockMvc.perform(post("/api/posts/{id}/comments", 7L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBlankText() throws Exception {
        var postId = createPostAndGetPostId();

        var jsonComment = """
                  {
                    "text": "",
                    "postId": %s
                  }
                """.formatted(postId);

        mockMvc.perform(post("/api/posts/{id}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createNullText() throws Exception {
        var postId = 42L;

        var jsonComment = """
                  {
                    "text": null,
                    "postId": %s
                  }
                """.formatted(postId);

        mockMvc.perform(post("/api/posts/{id}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update() throws Exception {
        var postId = createPostAndGetPostId();

        var id = createCommentAndGetId(postId, "Комментарий");

        var updatedComment = """
                  {
                    "id": %s,
                    "text": "Исправленный комментарий к посту",
                    "postId": %s
                  }
                """.formatted(id, postId);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", postId, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedComment))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.text").value("Исправленный комментарий к посту"));
    }

    @Test
    void updateWithDifferentPostId() throws Exception {
        var postId = createPostAndGetPostId();

        var id = createCommentAndGetId(postId, "Комментарий");

        var updatedComment = """
                  {
                    "id": %s,
                    "text": "Исправленный комментарий к посту",
                    "postId": %s
                  }
                """.formatted(id, postId + 42);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", postId, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateWithDifferentId() throws Exception {
        var postId = createPostAndGetPostId();

        var id = createCommentAndGetId(postId, "Комментарий");

        var updatedComment = """
                  {
                    "id": %s,
                    "text": "Исправленный комментарий к посту",
                    "postId": %s
                  }
                """.formatted(id + 42, postId);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", postId, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateWithoutId() throws Exception {
        var postId = createPostAndGetPostId();
        var id = createCommentAndGetId(postId, "Комментарий");

        var updatedComment = """
                  {
                    "text": "Исправленный комментарий к посту",
                    "postId": %s
                  }
                """.formatted(postId);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", postId, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateWithoutPostId() throws Exception {
        var postId = createPostAndGetPostId();
        var id = createCommentAndGetId(postId, "Комментарий");

        var updatedComment = """
                  {
                    "id": %s,
                    "text": "Исправленный комментарий к посту"
                  }
                """.formatted(id);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", postId, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateWithWrongPostId() throws Exception {
        var postId = createPostAndGetPostId();

        var id = createCommentAndGetId(postId, "Комментарий");

        var updatedComment = """
                  {
                    "id": %s,
                    "text": "Исправленный комментарий к посту",
                    "postId": %s
                  }
                """.formatted(id, 7L);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", 7L, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedComment))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateBlankText() throws Exception {
        var postId = createPostAndGetPostId();

        var id = createCommentAndGetId(postId, "Комментарий");

        var updatedComment = """
                  {
                    "id": %s,
                    "text": "",
                    "postId": %s
                  }
                """.formatted(id, postId);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", postId, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateNullText() throws Exception {
        var postId = createPostAndGetPostId();

        var id = createCommentAndGetId(postId, "Комментарий");

        var updatedComment = """
                  {
                    "id": %s,
                    "text": null,
                    "postId": %s
                  }
                """.formatted(id, postId);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", postId, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedComment))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete() throws Exception {
        var postId = createPostAndGetPostId();

        createCommentAndGetId(postId, "Комментарий 1");
        createCommentAndGetId(postId, "Комментарий 2");
        var id3 = createCommentAndGetId(postId, "Комментарий 3");
        createCommentAndGetId(postId, "Комментарий 4");

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/posts/{postId}/comments/{id}", postId, id3))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/{postId}/comments/{id}", postId, id3))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/posts/{postId}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void deleteWithWrongPostId() throws Exception {
        var postId = createPostAndGetPostId();

        var commentId = createCommentAndGetId(postId, "Комментарий 1");

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/posts/{postId}/comments/{id}", 7L, commentId))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByPostId() throws Exception {
        var postId = createPostAndGetPostId();

        createCommentAndGetId(postId, "Комментарий 1");
        createCommentAndGetId(postId, "Комментарий 2");
        createCommentAndGetId(postId, "Комментарий 3");
        createCommentAndGetId(postId, "Комментарий 4");

        mockMvc.perform(get("/api/posts/{postId}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].text", contains(
                        "Комментарий 1", "Комментарий 2", "Комментарий 3", "Комментарий 4")))
                .andExpect(jsonPath("$[0].postId").value(postId));
    }

    @Test
    void findById() throws Exception {
        var postId = createPostAndGetPostId();

        createCommentAndGetId(postId, "Комментарий 1");
        var id2 = createCommentAndGetId(postId, "Комментарий 2");

        mockMvc.perform(get("/api/posts/{postId}/comments/{id}", postId, id2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Комментарий 2"));
    }

    @Test
    void findByIdWithWrongPostId() throws Exception {
        var postId = createPostAndGetPostId();

        var id = createCommentAndGetId(postId, "Комментарий 1");

        mockMvc.perform(get("/api/posts/{postId}/comments/{id}", 7L, id))
                .andExpect(status().isNotFound());
    }


}
