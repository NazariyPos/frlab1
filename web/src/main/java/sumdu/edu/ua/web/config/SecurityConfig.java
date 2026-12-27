package sumdu.edu.ua.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                .requestMatchers("/login", "/register").permitAll()
                // health-check для Render і сторінка помилок — без входу
                .requestMatchers("/actuator/health/**", "/actuator/info", "/error").permitAll()
                // решта метрик — лише ADMIN
                .requestMatchers("/actuator/**").hasRole("ADMIN")
                // форми керування книгами мають стояти ДО загального правила GET /books/**
                .requestMatchers("/books/new", "/books/*/edit").hasRole("ADMIN")

                // API — будь-який авторизований
                .requestMatchers("/api/**").hasAnyRole("USER", "ADMIN")

                // перегляд книг/коментарів — USER і ADMIN
                .requestMatchers(HttpMethod.GET, "/books/**", "/comments/**").hasAnyRole("USER", "ADMIN")

                // зміна книг (створення/видалення) — лише ADMIN
                .requestMatchers(HttpMethod.POST, "/books/**").hasRole("ADMIN")

                // видалення коментарів — лише ADMIN
                .requestMatchers(HttpMethod.POST, "/comments/delete").hasRole("ADMIN")

                .anyRequest().authenticated()
        );

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/books", true)
                .failureUrl("/login?error")
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        );

        http.exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        new AntPathRequestMatcher("/api/**"))
        );


        return http.build();
    }
}