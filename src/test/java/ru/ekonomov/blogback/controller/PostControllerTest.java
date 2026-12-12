package ru.ekonomov.blogback.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class PostControllerTest extends AbstractWebTest {


    @Test
    void create() throws Exception {
        var json = """
                  {
                      "title": "Название поста 3",
                      "text": "Текст поста в формате Markdown...",
                      "tags": ["tag_1", "tag_2"]
                  }
                """;
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.text").value("Текст поста в формате Markdown..."))
                .andExpect(jsonPath("$.title").value("Название поста 3"))
                .andExpect(jsonPath("$.tags", contains("tag_1", "tag_2")));
    }

    @Test
    void findById() throws Exception {
        var json = """
                  {
                      "title": "Название поста 3",
                      "text": "Текст поста в формате Markdown...",
                      "tags": ["tag_1", "tag_2"]
                  }
                """;
        var posted = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andReturn();

        mockMvc.perform(get("/api/posts/{id}", getPostResponse(posted).id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Название поста 3"))
                .andReturn();

    }

    @Test
    void findPage() throws Exception {
        var json = """
                  {
                      "title": "Название поста 1",
                      "text": "Текст поста в формате Markdown...",
                      "tags": ["tag_1", "tag_2"]
                  }
                """;
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andReturn();

        var json2 = """
                  {
                      "title": "Название поста 2",
                      "text": "Текст поста в формате Markdown...",
                      "tags": ["tag_21", "tag_22"]
                  }
                """;
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json2))
                .andReturn();

        var json3 = """
                  {
                      "title": "Название поста 3",
                      "text": "Текст поста в формате Markdown...",
                      "tags": ["tag_31", "tag_22"]
                  }
                """;
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json3))
                .andReturn();

        mockMvc.perform(get("/api/posts")
                        .param("search", "")
                        .param("pageNumber", "1")
                        .param("pageSize", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(2)))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.lastPage").value(2))
                .andReturn();
    }

    @Test
    void deleteCascade() throws Exception {
        var postId = createPostAndGetPostId();
        var commentId = createCommentAndGetId(postId, "Comment 1");

        var post2Id = createPostAndGetPostId();
        createCommentAndGetId(post2Id, "Comment 2");

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/posts/{id}", postId))
                .andExpect(status().isOk());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/{id}", postId))
                .andExpect(status().isNotFound());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/{postId}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/{postId}/comments/{commentId}", postId, commentId))
                .andExpect(status().isNotFound());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/{id}", post2Id))
                .andExpect(status().isOk());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts/{postId}/comments", post2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void update() throws Exception {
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

        var postedId = getPostResponse(posted).id();

        var jsonUpdate = """
                  {
                      "id": %s,
                      "title": "Название поста другое",
                      "text": "Другой текст поста в формате Markdown...",
                      "tags": ["tag_11", "tag_12", "tag_13"]
                  }
                """.formatted(postedId);

        mockMvc.perform(put("/api/posts/{id}", postedId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Название поста другое"))
                .andExpect(jsonPath("$.text").value("Другой текст поста в формате Markdown..."))
                .andExpect(jsonPath("$.tags", contains("tag_11", "tag_12", "tag_13")));
    }

    @Test
    void updateWithDifferentId() throws Exception {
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

        var postedId = getPostResponse(posted).id();

        var jsonUpdate = """
                  {
                      "id": %s,
                      "title": "Название поста другое",
                      "text": "Другой текст поста в формате Markdown...",
                      "tags": ["tag_11", "tag_12", "tag_13"]
                  }
                """.formatted(postedId + 42);

        mockMvc.perform(put("/api/posts/{id}", postedId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUpdate))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateWithoutId() throws Exception {
        var postId = createPostAndGetPostId();

        var jsonUpdate = """
                  {
                      "title": "Название поста другое",
                      "text": "Другой текст поста в формате Markdown...",
                      "tags": ["tag_11", "tag_12"]
                  }
                """;

        mockMvc.perform(put("/api/posts/{id}", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUpdate))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addLike() throws Exception {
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
        var id = getPostResponse(posted).id();

        mockMvc.perform(post("/api/posts/{id}/likes", id))
                .andExpect(content().string("1"))
                .andReturn();
        mockMvc.perform(post("/api/posts/{id}/likes", id))
                .andExpect(content().string("2"))
                .andReturn();
        mockMvc.perform(post("/api/posts/{id}/likes", id))
                .andExpect(content().string("3"))
                .andReturn();
    }

    @Test
    void imageUpdateAndFind() throws Exception {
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

        var id = getPostResponse(posted).id();

        var image = "fake image".getBytes();

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/posts/{id}/image", id)
                        .file(new MockMultipartFile("image", "test.jpg", "image/jpeg", image)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/{id}/image", id))
                .andExpect(status().isOk())
                .andExpect(content().bytes(image))
                .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM));
    }

}
