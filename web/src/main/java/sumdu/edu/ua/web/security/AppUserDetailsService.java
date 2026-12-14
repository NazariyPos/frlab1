package sumdu.edu.ua.web.security;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.service.UserService;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserService userService;

    public AppUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userService.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        String role = (u.getRole() == null || u.getRole().isBlank()) ? "USER" : u.getRole();

        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(role)
                .build();
    }
}