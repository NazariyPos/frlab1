package sumdu.edu.ua.persistence.jpa;

import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import java.util.Optional;

@Repository
public class JpaBookRepositoryAdapter implements CatalogRepositoryPort {

    private final BookJpaRepository repo;

    public JpaBookRepositoryAdapter(BookJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {
        var pageable = org.springframework.data.domain.PageRequest.of(
                request.getPage(), request.getSize(),
                org.springframework.data.domain.Sort.by("id"));

        org.springframework.data.domain.Page<Book> page = repo.findAll(pageable);

        return new Page<>(page.getContent(), request, page.getTotalElements());
    }

    @Override
    public Optional<Book> findById(Long id) {
        return repo.findById(id);
    }

    @Override
    public Book save(Book book) {
        return repo.save(book);
    }

    @Override
    public void delete(Book book) {
        repo.delete(book);
    }
}