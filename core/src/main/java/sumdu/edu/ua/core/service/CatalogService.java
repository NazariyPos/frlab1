package sumdu.edu.ua.core.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exceptions.BookNotFoundException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

@Service
public class CatalogService {

    private static final int MAX_LENGTH = 255;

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

    @Transactional(readOnly = true)
    public Book getById(long id) {
        return repo.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Книгу з id=" + id + " не знайдено"));
    }

    @Transactional
    public Book add(String title, String author, Integer pubYear) {
        return repo.save(fill(new Book(), title, author, pubYear));
    }

    @Transactional
    public Book update(long id, String title, String author, Integer pubYear) {
        return repo.save(fill(getById(id), title, author, pubYear));
    }

    @Transactional
    public void delete(long id) {
        repo.delete(getById(id));
    }

    private static Book fill(Book book, String title, String author, Integer pubYear) {
        requireText(title, "Вкажіть назву книги");
        requireText(author, "Вкажіть автора книги");
        if (pubYear == null || pubYear <= 0) {
            throw new IllegalArgumentException("Вкажіть коректний рік видання");
        }
        book.setTitle(title.trim());
        book.setAuthor(author.trim());
        book.setPubYear(pubYear);
        return book;
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        if (value.trim().length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Максимальна довжина поля — " + MAX_LENGTH + " символів");
        }
    }
}
