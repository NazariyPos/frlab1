package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.Instant;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;
    private final CatalogService catalogService;
    private final UserService userService;

    public CommentController(CommentService commentService,
                             CatalogService catalogService,
                             UserService userService) {
        this.commentService = commentService;
        this.catalogService = catalogService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam long bookId, Model model) {
        var book = catalogService.findById(bookId);
        if (book == null) return "redirect:/books";

        model.addAttribute("book", book);
        model.addAttribute("comments",
                commentService.list(bookId, new PageRequest(0, 50)).getItems());
        model.addAttribute("users", userService.findAll());
        return "book-comments";
    }

    @PostMapping
    public String add(@RequestParam long bookId,
                      @RequestParam long userId,
                      @RequestParam String text) {
        commentService.add(bookId, userId, text);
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