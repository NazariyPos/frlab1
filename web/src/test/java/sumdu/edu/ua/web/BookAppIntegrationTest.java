package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import java.util.Locale;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BookAppIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CatalogService catalog;
    @Autowired CommentService comments;

    private Book book() {
        return catalog.add("Кобзар", "Тарас Шевченко", 1840);
    }

    @Test
    void healthIsPublicAndUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }

    @Test
    void metricsRequireAdmin() throws Exception {
        mvc.perform(get("/actuator/metrics").accept(MediaType.TEXT_HTML)).andExpect(status().is3xxRedirection());
        mvc.perform(get("/actuator/metrics").with(user("alice"))).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/metrics").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void anonymousIsRedirectedToLoginAndApiReturns401() throws Exception {
        mvc.perform(get("/books").accept(MediaType.TEXT_HTML)).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/api/books")).andExpect(status().isUnauthorized());
    }

    @Test
    void registeredUserCanLogIn() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "newuser").param("password", "secret123"))
                .andExpect(redirectedUrl("/login?registered"));
        mvc.perform(formLogin().user("newuser").password("secret123"))
                .andExpect(authenticated().withUsername("newuser").withRoles("USER"));
    }

    @Test
    @WithMockUser(username = "alice")
    void userCannotManageBooks() throws Exception {
        long id = book().getId();
        mvc.perform(get("/books/new")).andExpect(status().isForbidden());
        mvc.perform(get("/books/{id}/edit", id)).andExpect(status().isForbidden());
        mvc.perform(post("/books").with(csrf())
                .param("title", "t").param("author", "a").param("pubYear", "2000"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/books/{id}/delete", id).with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminManagesBooks() throws Exception {
        mvc.perform(post("/books").with(csrf())
                        .param("title", "Тигролови").param("author", "Іван Багряний").param("pubYear", "1944"))
                .andExpect(redirectedUrl("/books"));
        mvc.perform(get("/books")).andExpect(content().string(containsString("Тигролови")));

        long id = book().getId();
        mvc.perform(get("/books/{id}/edit", id)).andExpect(status().isOk());
        mvc.perform(post("/books/{id}/edit", id).with(csrf())
                        .param("title", "Гайдамаки").param("author", "Тарас Шевченко").param("pubYear", "1841"))
                .andExpect(redirectedUrl("/books"));
        assertEquals("Гайдамаки", catalog.getById(id).getTitle());

        mvc.perform(post("/books/{id}/delete", id).with(csrf())).andExpect(redirectedUrl("/books"));
        assertNull(catalog.findById(id));
        mvc.perform(get("/books/{id}/edit", id)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void invalidBookShowsFormAgain() throws Exception {
        for (String year : new String[]{"", "abc", "-5"}) {
            mvc.perform(post("/books").with(csrf())
                            .param("title", "t").param("author", "a").param("pubYear", year))
                    .andExpect(status().isOk())
                    .andExpect(view().name("book-add"))
                    .andExpect(model().attributeExists("error"));
        }
    }

    @Test
    void commentsBelongToTheirAuthor() throws Exception {
        long bookId = book().getId();
        String url = "/comments?bookId=" + bookId;
        mvc.perform(post("/comments").with(csrf()).with(user("alice"))
                        .param("bookId", "" + bookId).param("text", "Чудова книга"))
                .andExpect(redirectedUrl(url));
        var saved = comments.list(bookId, new PageRequest(0, 10)).getItems().get(0);
        assertEquals("alice", saved.getUser().getUsername());
        String id = saved.getId().toString();

        mvc.perform(get(url).with(user("alice"))).andExpect(content().string(containsString("/comments/edit")));
        mvc.perform(get(url).with(user("bob"))).andExpect(content().string(not(containsString("/comments/edit"))));

        mvc.perform(post("/comments/edit").with(csrf()).with(user("bob"))
                        .param("bookId", "" + bookId).param("commentId", id).param("text", "hack"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/comments/edit").with(csrf()).with(user("alice"))
                        .param("bookId", "" + bookId).param("commentId", id).param("text", "Оновлено"))
                .andExpect(redirectedUrl(url));
        assertEquals("Оновлено", comments.list(bookId, new PageRequest(0, 10)).getItems().get(0).getText());

        mvc.perform(post("/comments/delete").with(csrf()).with(user("alice"))
                        .param("bookId", "" + bookId).param("commentId", id)
                        .param("createdAt", saved.getCreatedAt().toString()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/comments/delete").with(csrf()).with(user("admin").roles("ADMIN"))
                        .param("bookId", "" + bookId).param("commentId", id)
                        .param("createdAt", saved.getCreatedAt().toString()))
                .andExpect(redirectedUrl(url));
        assertEquals(0, comments.list(bookId, new PageRequest(0, 10)).getTotal());
    }

    @Test
    void apiReturnsBooksWithoutUserData() throws Exception {
        long bookId = book().getId();
        comments.add(bookId, "alice", "текст");
        mvc.perform(get("/api/books").with(user("alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", hasItem("Кобзар")))
                .andExpect(content().string(not(containsString("password"))));
    }

    @Test
    @WithMockUser
    void defaultLanguageIsUkrainianRegardlessOfSystemLocale() throws Exception {
        Locale system = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        try {
            mvc.perform(get("/books")).andExpect(content().string(containsString("Каталог книг")));
            mvc.perform(get("/books").param("lang", "en")).andExpect(content().string(containsString("Books catalog")));
        } finally {
            Locale.setDefault(system);
        }
    }
}
