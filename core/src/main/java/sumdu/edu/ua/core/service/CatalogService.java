package sumdu.edu.ua.core.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

@Service
public class CatalogService {

    private final CatalogRepositoryPort repo;

    public CatalogService(CatalogRepositoryPort repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public Page<Book> search(String query, PageRequest request) {
        return repo.search(query, request);
    }

    @Transactional(readOnly = true)
    public Book findById(long id) {
        return repo.findById(id).orElse(null);
    }

    @Transactional
    public Book add(String title, String author, int pubYear) {
        if (title == null || title.isBlank())   throw new IllegalArgumentException("title required");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("author required");
        if (pubYear <= 0)                       throw new IllegalArgumentException("invalid pubYear");

        Book b = new Book();
        b.setTitle(title.trim());
        b.setAuthor(author.trim());
        b.setPubYear(pubYear);
        return repo.save(b);
    }
}