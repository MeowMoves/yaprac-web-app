package org.example.impl;

import org.example.api.BlogService;
import org.example.api.dto.CommentDto;
import org.example.api.dto.PageDto;
import org.example.api.dto.PostCreateUpdateDto;
import org.example.api.dto.PostDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class BlogServiceImpl implements BlogService {

    private final JdbcTemplate jdbcTemplate;

    public BlogServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PageDto getPosts(String search, int pageNumber, int pageSize) {
        String searchPattern = "%" + (search == null ? "" : search) + "%";

        // Считаем общее количество постов для пагинации
        Long totalPosts = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM posts WHERE title LIKE ? OR text LIKE ?",
                Long.class, searchPattern, searchPattern);
        if (totalPosts == null) totalPosts = 0L;

        // Вычисляем флаги пагинации
        int lastPage = (int) Math.ceil((double) totalPosts / pageSize);
        if (lastPage == 0) lastPage = 1; // Если постов нет, считаем, что страница одна
        boolean hasPrev = pageNumber > 1;
        boolean hasNext = pageNumber < lastPage;

        // Получаем посты с OFFSET и LIMIT
        int offset = (pageNumber - 1) * pageSize;
        String sql = "SELECT * FROM posts WHERE title LIKE ? OR text LIKE ? ORDER BY id DESC LIMIT ? OFFSET ?";

        List<PostDto> posts = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    PostDto post = new PostDto();
                    post.setId(rs.getLong("id"));
                    post.setTitle(rs.getString("title"));
                    post.setText(truncateText(rs.getString("text"), 128));
                    post.setTags(parseTags(rs.getString("tags")));
                    post.setLikesCount(rs.getLong("likes_count"));
                    post.setCommentsCount(getCommentsCount(rs.getLong("id")));
                    return post;
                },
                searchPattern, searchPattern, pageSize, offset);

        PageDto response = new PageDto();
        response.setPosts(posts);
        response.setHasPrev(hasPrev);
        response.setHasNext(hasNext);
        response.setLastPage(lastPage);
        return response;
    }

    @Override
    public PostDto getPost(Long id) {
        String sql = "SELECT * FROM posts WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, postRowMapper, id);
    }

    @Override
    @Transactional
    public PostDto createPost(PostCreateUpdateDto request) {
        String sql = "INSERT INTO posts (title, text, tags, likes_count) VALUES (?, ?, ?, 0)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, request.getTitle());
            ps.setString(2, request.getText());
            ps.setString(3, joinTags(request.getTags()));
            return ps;
        }, keyHolder);

        Long newId = keyHolder.getKey().longValue();
        return getPost(newId);
    }

    @Override
    @Transactional
    public PostDto updatePost(Long id, PostCreateUpdateDto request) {
        String sql = "UPDATE posts SET title = ?, text = ?, tags = ? WHERE id = ?";
        jdbcTemplate.update(sql, request.getTitle(), request.getText(), joinTags(request.getTags()), id);
        return getPost(id);
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        jdbcTemplate.update("DELETE FROM comments WHERE post_id = ?", id);
        jdbcTemplate.update("DELETE FROM posts WHERE id = ?", id);
    }

    @Override
    @Transactional
    public Long incrementLikes(Long id) {
        String sql = "UPDATE posts SET likes_count = likes_count + 1 WHERE id = ?";
        jdbcTemplate.update(sql, id);
        return jdbcTemplate.queryForObject(
                "SELECT likes_count FROM posts WHERE id = ?", Long.class, id);
    }

    @Override
    public void updateImage(Long id, byte[] imageBytes) {
        String sql = "UPDATE posts SET image_data = ? WHERE id = ?";
        jdbcTemplate.update(sql, imageBytes, id);
    }

    @Override
    public byte[] getImage(Long id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT image_data FROM posts WHERE id = ?", byte[].class, id);
        } catch (Exception e) {
            return new byte[0]; // Если картинки нет
        }
    }

    @Override
    public List<CommentDto> getComments(Long postId) {
        String sql = "SELECT * FROM comments WHERE post_id = ? ORDER BY id ASC";
        return jdbcTemplate.query(sql, commentRowMapper, postId);
    }

    @Override
    public CommentDto getComment(Long postId, Long commentId) {
        String sql = "SELECT * FROM comments WHERE post_id = ? AND id = ?";
        return jdbcTemplate.queryForObject(sql, commentRowMapper, postId, commentId);
    }

    @Override
    @Transactional
    public CommentDto addComment(Long postId, CommentDto request) {
        String sql = "INSERT INTO comments (post_id, text) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, postId);
            ps.setString(2, request.getText());
            return ps;
        }, keyHolder);

        Long newId = keyHolder.getKey().longValue();
        return getComment(postId, newId);
    }

    @Override
    @Transactional
    public CommentDto updateComment(Long postId, Long commentId, CommentDto request) {
        String sql = "UPDATE comments SET text = ? WHERE post_id = ? AND id = ?";
        jdbcTemplate.update(sql, request.getText(), postId, commentId);
        return getComment(postId, commentId);
    }

    @Override
    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        String sql = "DELETE FROM comments WHERE post_id = ? AND id = ?";
        jdbcTemplate.update(sql, postId, commentId);
    }


    // --- RowMappers ---

    private final RowMapper<PostDto> postRowMapper = (rs, rowNum) -> {
        PostDto post = new PostDto();
        post.setId(rs.getLong("id"));
        post.setTitle(rs.getString("title"));
        post.setText(rs.getString("text"));
        post.setTags(parseTags(rs.getString("tags")));
        post.setLikesCount(rs.getLong("likes_count"));
        post.setCommentsCount(getCommentsCount(rs.getLong("id")));
        return post;
    };

    private final RowMapper<CommentDto> commentRowMapper = (rs, rowNum) -> {
        CommentDto comment = new CommentDto();
        comment.setId(rs.getLong("id"));
        comment.setText(rs.getString("text"));
        comment.setPostId(rs.getLong("post_id"));
        return comment;
    };

    private List<String> parseTags(String tags) {
        if (tags == null || tags.isBlank()) return Collections.emptyList();
        return Arrays.stream(tags.split(",")).map(String::trim).toList();
    }

    private String joinTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) return "";
        return String.join(",", tags);
    }

    private Long getCommentsCount(Long postId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM comments WHERE post_id = ?", Long.class, postId);
        return count != null ? count : 0L;
    }

    private String truncateText(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "...";
    }

}
