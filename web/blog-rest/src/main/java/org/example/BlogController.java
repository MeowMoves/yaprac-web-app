package org.example;

import org.example.dto.CommentRequest;
import org.example.dto.PageResponseRequest;
import org.example.dto.PostCreateUpdateRequest;
import org.example.dto.PostFullRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class BlogController {

    /**
     * Получение списка постов с пагинацией и поиском
     * @param search - поиск ро строке
     * @param pageNumber - номер текущей страницы
     * @param pageSize - число постов на странице
     */
    @GetMapping
    public ResponseEntity<PageResponseRequest> getPosts(
            @RequestParam("search") String search,
            @RequestParam("pageNumber") int pageNumber,
            @RequestParam("pageSize") int pageSize) {
        return ResponseEntity.ok(new PageResponseRequest()); // Заглушка
    }

    /**
     * Получение поста по айди
     * @param id - айди поста
     */
    @PostMapping("/{id}")
    public ResponseEntity<PostFullRequest> getPost(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(new PostFullRequest()); // Заглушка
    }

    /**
     * Добавление поста
     * @param request - запрос на добавление поста
     */
    @PostMapping
    public ResponseEntity<PostFullRequest> createPost(
            @RequestBody PostCreateUpdateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new PostFullRequest()); // Заглушка
    }

    /**
     * Редактирование поста
     * @param id - айди поста
     * @param request - запрос на редактирование поста
     */
    @PutMapping("/{id}")
    public ResponseEntity<PostFullRequest> updatePost(
            @PathVariable("id") Long id,
            @RequestBody PostCreateUpdateRequest request) {
        return ResponseEntity.ok(new PostFullRequest()); // Заглушка
    }

    /**
     * Удаление поста
     * @param id - айди поста
     * @return
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok().build(); // Заглушка
    }

    /**
     * Увеличение лайков
     * @param id - айди лайка
     */
    @PostMapping("/{id}/likes")
    public ResponseEntity<Long> incrementLikes(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(1L); // Заглушка
    }

    /**
     * Получение картинки поста
     * @param id - айди поста
     */
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(
            @PathVariable("id") Long id) {
        byte[] imageBytes = new byte[0]; // Заглушка
        return ResponseEntity.ok()
                .body(imageBytes);
    }

    /**
     * Обновление картинки поста
     * @param id - айди поста
     * @param image - файл картинки
     */
    @PutMapping("/{id}/image")
    public ResponseEntity<Void> updateImage(
            @PathVariable("id") Long id,
            @RequestParam("image") MultipartFile image) {
        return ResponseEntity.ok().build(); // Заглушка
    }

    /**
     * Получение комментариев поста
     * @param id - айди поста
     */
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentRequest>> getComments(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(List.of()); // Заглушка
    }

    /**
     * Получение конкретного комментария
     * @param id - айди поста
     * @param commentId - айди комментария
     */
    @GetMapping("/{id}/comments/{commentId}")
    public ResponseEntity<CommentRequest> getComment(
            @PathVariable("id") Long id,
            @PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok(new CommentRequest()); // Заглушка
    }

    /**
     * Редактирование комментария
     * @param id - айди поста
     * @param commentId - айди комментария
     * @param request - запрос на редактирование комментария
     */
    @PutMapping("/{id}/comments/{commentId}")
    public ResponseEntity<CommentRequest> updateComment(
            @PathVariable("id") Long id,
            @PathVariable("commentId") Long commentId,
            @RequestBody CommentRequest request) {
        return ResponseEntity.ok(new CommentRequest()); // Заглушка
    }

    /**
     * Удаление комментария
     * @param id - айди поста
     * @param commentId - айди комментария
     */
    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable("id") Long id,
            @PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok().build(); // Заглушка
    }
}
