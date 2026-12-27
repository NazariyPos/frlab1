package sumdu.edu.ua.web.controller.dto;

import sumdu.edu.ua.core.domain.Book;

/** Відповідь REST API: без зв'язків, щоб не серіалізувати коментарі та дані користувачів. */
public record BookResponse(Long id, String title, String author, Integer pubYear) {
    public static BookResponse from(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(), b.getPubYear());
    }
}
