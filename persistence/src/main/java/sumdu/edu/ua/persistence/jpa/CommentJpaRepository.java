package sumdu.edu.ua.persistence.jpa;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import sumdu.edu.ua.core.domain.Comment;

import java.util.List;

public interface CommentJpaRepository extends JpaRepository<Comment, Long> {

    Page<Comment> findByBookIdOrderByCreatedAtDesc(Long bookId, Pageable pageable);

    List<Comment> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByBookId(Long bookId);
}