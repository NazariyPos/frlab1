package sumdu.edu.ua.web.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.time.Instant;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;
    private final CatalogService catalogService;

    public CommentController(CommentService commentService, CatalogService catalogService) {
        this.commentService = commentService;
        this.catalogService = catalogService;
    }

    @GetMapping
    public String list(@RequestParam long bookId, Principal principal, Model model) {
        var book = catalogService.findById(bookId);
        if (book == null) return "redirect:/books";
        model.addAttribute("book", book);
        model.addAttribute("comments",
                commentService.list(bookId, new PageRequest(0, 50)).getItems());
        model.addAttribute("currentUser", principal.getName());
        return "book-comments";
    }

    /** Автор коментаря — завжди поточний користувач, а не значення з форми. */
    @PostMapping
    public String add(@RequestParam long bookId,
                      @RequestParam String text,
                      Principal principal) {
        commentService.add(bookId, principal.getName(), text);
        return "redirect:/comments?bookId=" + bookId;
    }

    @PostMapping("/edit")
    public String edit(@RequestParam long bookId,
                       @RequestParam long commentId,
                       @RequestParam String text,
                       Principal principal,
                       HttpServletRequest request) {
        commentService.update(bookId, commentId, principal.getName(),
                request.isUserInRole("ADMIN"), text);
        return "redirect:/comments?bookId=" + bookId;
    }

    @PostMapping("/delete")
    public String delete(@RequestParam long bookId,
                         @RequestParam long commentId,
                         @RequestParam
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                         Instant createdAt) {
        commentService.delete(bookId, commentId, createdAt);
        return "redirect:/comments?bookId=" + bookId;
    }
}
