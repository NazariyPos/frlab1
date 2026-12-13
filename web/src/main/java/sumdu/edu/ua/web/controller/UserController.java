package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

@Controller
@RequestMapping("/users")
public class UserController {

    private final CommentService commentService;
    private final UserService userService;

    public UserController(CommentService commentService, UserService userService) {
        this.commentService = commentService;
        this.userService = userService;
    }

    @GetMapping("/{id}/comments")
    public String userComments(@PathVariable Long id, Model model) {
        var user = userService.findById(id);
        if (user == null) return "redirect:/books";

        model.addAttribute("username", user.getUsername());
        model.addAttribute("comments", commentService.getCommentsByUser(id));
        return "user-comments";
    }
}