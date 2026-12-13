package sumdu.edu.ua.persistence.jpa;

import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaUserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository repo;

    public JpaUserRepositoryAdapter(UserJpaRepository repo) {
        this.repo = repo;
    }

    @Override public Optional<User> findById(Long id) { return repo.findById(id); }
    @Override public Optional<User> findByUsername(String u) { return repo.findByUsername(u); }
    @Override public List<User> findAll() { return repo.findAll(); }
    @Override public User save(User user) { return repo.save(user); }
}