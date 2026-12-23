package com.eshwar.tracker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
        return http.csrf(c -> c.disable()) // no session cookie: every request sends its own header
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a.requestMatchers("/error").permitAll().anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults()).build();
    }

    @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService userDetails(UserRepo users) {
        return name -> users.findByUsername(name)
            .map(u -> org.springframework.security.core.userdetails.User
                .withUsername(u.username).password(u.passwordHash).roles(u.role.name()).build())
            .orElseThrow(() -> new UsernameNotFoundException(name));
    }

    /** Creates one demo account per role on first start. */
    @Bean CommandLineRunner seed(UserRepo users, PasswordEncoder encoder, @Value("${app.demo-password}") String password) {
        return args -> {
            for (var role : com.eshwar.tracker.User.Role.values()) {
                String name = role.name().toLowerCase();
                if (users.findByUsername(name).isPresent()) continue;
                var u = new com.eshwar.tracker.User();
                u.username = name;
                u.role = role;
                u.passwordHash = encoder.encode(password);
                users.save(u);
            }
        };
    }
}
