package sumdu.edu.ua.core.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class CommentService {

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
    public void delete(long bookId, long commentId) {
        Comment c = repo.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("comment not found"));
        if (!c.getBook().getId().equals(bookId)) {
            throw new IllegalArgumentException("comment does not belong to this book");
        }
        if (Duration.between(c.getCreatedAt(), Instant.now()).toHours() > 24) {
            throw new IllegalStateException("Comment too old to delete");
        }
        repo.delete(c);
    }
}