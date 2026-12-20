package sumdu.edu.ua.persistence.jpa;

import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaCommentRepositoryAdapter implements CommentRepositoryPort {

    private final CommentJpaRepository repo;

    public JpaCommentRepositoryAdapter(CommentJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public Comment save(Comment c) { return repo.save(c); }

    @Override
    public Optional<Comment> findById(Long id) { return repo.findById(id); }

    @Override
    public Page<Comment> list(long bookId, PageRequest request) {
        var pageable = org.springframework.data.domain.PageRequest.of(
                request.getPage(), request.getSize());

        var page = repo.findByBookIdOrderByCreatedAtDesc(bookId, pageable);

        return new Page<>(page.getContent(), request, page.getTotalElements());
    }

    @Override
    public List<Comment> findByUserId(Long userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public void delete(long bookId, long commentId) {
        repo.findById(commentId).ifPresent(c -> {
            if (c.getBook() != null && c.getBook().getId().equals(bookId)) {
                repo.delete(c);
            }
        });
    }
}