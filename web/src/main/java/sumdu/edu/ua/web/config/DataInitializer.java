package sumdu.edu.ua.web.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner hashLegacyPasswords(UserRepositoryPort repo, PasswordEncoder encoder) {
        return args -> {
            for (User u : repo.findAll()) {
                String p = u.getPassword();
                if (p != null && !p.startsWith("$2")) {
                    u.setPassword(encoder.encode(p));
                    repo.save(u);
                }
            }
        };
    }
}