package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;

import java.util.List;
import java.util.Optional;

public interface CommentRepositoryPort {
    Comment save(Comment c);
    Optional<Comment> findById(Long id);
    Page<Comment> list(long bookId, PageRequest request);
    List<Comment> findByUserId(Long userId);
    void delete(long bookId, long commentId);
}