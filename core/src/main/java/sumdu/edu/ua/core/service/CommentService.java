package sumdu.edu.ua.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exceptions.CommentTooOldException;
import sumdu.edu.ua.core.exceptions.InvalidCommentDeleteException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentService.class);

    private final CommentRepositoryPort repo;
    private final CatalogRepositoryPort bookRepo;
    private final UserRepositoryPort userRepo;

    public CommentService(CommentRepositoryPort repo,
                          CatalogRepositoryPort bookRepo,
                          UserRepositoryPort userRepo) {
        this.repo = repo;
        this.bookRepo = bookRepo;
        this.userRepo = userRepo;
    }

    public CommentService(CommentRepositoryPort repo) {
        this(repo, null, null);
    }

    @Transactional
    public void add(long bookId, long userId, String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("text required");

        Book book = bookRepo.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("book not found"));
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found"));

        Comment c = new Comment();
        c.setBook(book);
        c.setUser(user);
        c.setText(text.trim());
        c.setCreatedAt(Instant.now());
        repo.save(c);
    }

    @Transactional(readOnly = true)
    public Page<Comment> list(long bookId, PageRequest request) {
        return repo.list(bookId, request);
    }

    @Transactional(readOnly = true)
    public List<Comment> getCommentsByUser(long userId) {
        return repo.findByUserId(userId);
    }

    @Transactional
    public void delete(long bookId, long commentId, Instant createdAt) {
        if (bookId <= 0 || commentId <= 0) {
            log.warn("Invalid delete request: bookId={}, commentId={}", bookId, commentId);
            throw new InvalidCommentDeleteException(
                    "Некоректний ідентифікатор книги або коментаря");
        }
        if (createdAt == null) {
            log.warn("Invalid delete request: missing createdAt for commentId={}", commentId);
            throw new InvalidCommentDeleteException(
                    "Не вказано дату створення коментаря");
        }
        if (Duration.between(createdAt, Instant.now()).toHours() > 24) {
            log.warn("Comment too old to delete: commentId={}, createdAt={}", commentId, createdAt);
            throw new CommentTooOldException(
                    "Коментар створено більше ніж 24 години тому і не може бути видалений");
        }
        repo.delete(bookId, commentId);
    }
}