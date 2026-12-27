package sumdu.edu.ua.web.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    /** Хешує паролі з V2__seed.sql і задає пароль admin зі змінної середовища. */
    @Bean
    CommandLineRunner initPasswords(UserRepositoryPort repo, PasswordEncoder encoder,
                                    @Value("${app.admin.password:}") String adminPassword) {
        return args -> {
            for (User u : repo.findAll()) {
                String p = u.getPassword();
                if (p != null && !p.startsWith("$2")) {
                    u.setPassword(encoder.encode(p));
                    repo.save(u);
                }
            }
            if (adminPassword.isBlank()) {
                log.warn("APP_ADMIN_PASSWORD is not set: account 'admin' keeps its current password");
                return;
            }
            repo.findByUsername("admin")
                    .filter(admin -> !encoder.matches(adminPassword, admin.getPassword()))
                    .ifPresent(admin -> {
                        admin.setPassword(encoder.encode(adminPassword));
                        repo.save(admin);
                        log.info("Password of 'admin' updated from APP_ADMIN_PASSWORD");
                    });
        };
    }
}
