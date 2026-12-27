package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.web.controller.dto.BookForm;
import sumdu.edu.ua.web.mail.MailService;

@Controller
@RequestMapping("/books")
public class BookController {

    private static final Logger log = LoggerFactory.getLogger(BookController.class);

    private final CatalogService catalogService;
    private final MailService mailService;

    public BookController(CatalogService catalogService, MailService mailService) {
        this.catalogService = catalogService;
        this.mailService = mailService;
    }

    @GetMapping
    public String getAllBooks(Model model) {
        var books = catalogService.search(null, new PageRequest(0, 100)).getItems();
        model.addAttribute("books", books);
        return "books";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("bookForm", new BookForm());
        return "book-add";
    }

    @PostMapping
    public String addBook(@ModelAttribute("bookForm") BookForm form,
                          BindingResult binding, Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("error", "Рік має бути цілим числом");
            return "book-add";
        }
        Book saved;
        try {
            saved = catalogService.add(form.getTitle(), form.getAuthor(), form.getPubYear());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "book-add";
        }
        try {
            mailService.sendNewBookEmail(saved);
        } catch (RuntimeException ex) {
            // книга вже збережена: збій пошти не повинен ламати додавання
            log.warn("Book {} saved, but notification was not sent: {}", saved.getId(), ex.getMessage());
        }
        return "redirect:/books";
    }

    @GetMapping("/{bookId}/edit")
    public String showEditForm(@PathVariable long bookId, Model model) {
        Book book = catalogService.getById(bookId);
        model.addAttribute("bookId", bookId);
        model.addAttribute("bookForm",
                new BookForm(book.getTitle(), book.getAuthor(), book.getPubYear()));
        return "book-edit";
    }

    @PostMapping("/{bookId}/edit")
    public String editBook(@PathVariable long bookId,
                           @ModelAttribute("bookForm") BookForm form,
                           BindingResult binding, Model model) {
        model.addAttribute("bookId", bookId);
        if (binding.hasErrors()) {
            model.addAttribute("error", "Рік має бути цілим числом");
            return "book-edit";
        }
        try {
            catalogService.update(bookId, form.getTitle(), form.getAuthor(), form.getPubYear());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "book-edit";
        }
        return "redirect:/books";
    }

    @PostMapping("/{bookId}/delete")
    public String deleteBook(@PathVariable long bookId) {
        catalogService.delete(bookId);
        return "redirect:/books";
    }
}
