package ru.ekonomov.blogback.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.ekonomov.blogback.model.Comment;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcTemplateCommentRepository implements CommentRepository {

    private static final RowMapper<Comment> COMMENT_ROW_MAPPER = (rs, rownum) ->
            new Comment(rs.getLong("id"),
                    rs.getLong("post_id"),
                    rs.getString("text"),
                    rs.getObject("created_at", OffsetDateTime.class).toZonedDateTime()
            );

    private final JdbcTemplate jdbcTemplate;

    public JdbcTemplateCommentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Comment> findAllByPostId(long postId) {
        return jdbcTemplate.query("""
                          select id, post_id, text, created_at
                            from comments
                           where post_id = ?
                        order by created_at, id
                        """,
                COMMENT_ROW_MAPPER,
                postId);
    }

    @Override
    public Optional<Comment> findById(long postId, long id) {
        return jdbcTemplate.query("""
                        select id, post_id, text, created_at
                          from comments
                         where id = ?
                           and post_id = ?
                        """,
                COMMENT_ROW_MAPPER,
                id,
                postId).stream().findFirst();
    }

    /**
     * Пустой результат означает, что поста с указанным id не существует.
     */
    @Override
    public Optional<Comment> create(long postId, Comment comment) {
        return jdbcTemplate.query("""
                                insert into comments(post_id, text)
                                select p.id, ?
                                  from posts p
                                 where p.id = ?
                                   for key share
                                returning id, post_id, text, created_at""",
                        COMMENT_ROW_MAPPER,
                        comment.getText(),
                        postId)
                .stream().findFirst();
    }

    @Override
    public Optional<Comment> update(long postId, long id, Comment comment) {
        return jdbcTemplate.query("""
                          update comments
                          set text = ?
                        where id = ?
                          and post_id = ?
                        returning id, post_id, text, created_at""",
                COMMENT_ROW_MAPPER,
                comment.getText(),
                id,
                postId).stream().findFirst();
    }

    @Override
    public int deleteById(long postId, long id) {
        return jdbcTemplate.update("""
                        delete
                          from comments
                         where id = ?
                           and post_id = ?""",
                id,
                postId);
    }
}
