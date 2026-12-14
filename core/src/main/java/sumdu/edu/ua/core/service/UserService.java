package sumdu.edu.ua.core.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepositoryPort repo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepositoryPort repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public User findById(long id) {
        return repo.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return repo.findByUsername(username);
    }

    @Transactional
    public User register(String username, String rawPassword, String role) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("username required");
        if (rawPassword == null || rawPassword.length() < 6)
            throw new IllegalArgumentException("password must be at least 6 characters");

        if (repo.findByUsername(username.trim()).isPresent())
            throw new IllegalArgumentException("username already taken");

        User u = new User();
        u.setUsername(username.trim());
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(role == null || role.isBlank() ? "USER" : role);
        return repo.save(u);
    }
}