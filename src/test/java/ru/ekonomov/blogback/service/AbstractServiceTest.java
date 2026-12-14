package ru.ekonomov.blogback.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.ekonomov.blogback.repository.CommentRepository;
import ru.ekonomov.blogback.repository.PostRepository;

@SpringBootTest(classes = {CommentService.class, PostService.class})
public abstract class AbstractServiceTest {

    @MockitoBean
    CommentRepository commentRepository;

    @MockitoBean
    PostRepository postRepository;

    @Autowired
    CommentService commentService;

    @Autowired
    PostService postService;
}
