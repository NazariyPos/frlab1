package sumdu.edu.ua.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.web.controller.dto.BookResponse;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookRestController {

    private final CatalogService catalogService;

    public BookRestController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<BookResponse> list() {
        return catalogService.search(null, new PageRequest(0, 100)).getItems()
                .stream().map(BookResponse::from).toList();
    }
}