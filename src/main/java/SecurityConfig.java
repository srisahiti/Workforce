package com.workforce.workforce_platform;

import com.workforce.workforce_platform.model.Employee;
import com.workforce.workforce_platform.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class SecurityConfig {

    @Value("${MANAGER_PASSWORD}")
    private String managerPassword;

    @Value("${DEMO_PASSWORD:}")
    private String demoPassword;

    private final EmployeeRepository employees;

    public SecurityConfig(EmployeeRepository employees) {
        this.employees = employees;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(PasswordEncoder encoder) {
        String managerHash = encoder.encode(managerPassword);
        return username -> {
            if (username.equals("manager")) {
                return User.withUsername("manager").password(managerHash).roles("MANAGER").build();
            }
            if (!username.matches("\\d{1,9}")) throw new UsernameNotFoundException(username);
            Employee e = employees.findById(Integer.parseInt(username))
                    .filter(x -> x.getPassword() != null)
                    .orElseThrow(() -> new UsernameNotFoundException(username));
            return User.withUsername(username).password(e.getPassword()).roles("EMPLOYEE").build();
        };
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/register.html", "/csrf.js", "/theme.css", "/dashboard.js", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/employees/register").permitAll()
                        .requestMatchers("/employee.html").hasRole("EMPLOYEE")
                        .requestMatchers("/api/employees/stats").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.GET, "/api/projects").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/employees/{id}", "/api/employees/{id}/recommendations")
                        .access((user, ctx) -> new AuthorizationDecision(
                                user.get().getName().equals("manager")
                                        || user.get().getName().equals(ctx.getVariables().get("id"))))
                        .anyRequest().hasRole("MANAGER"))
                .formLogin(form -> form.successHandler((req, res, user) ->
                        res.sendRedirect(user.getName().equals("manager")
                                ? "/manager.html"
                                : "/employee.html?id=" + user.getName())))
                .csrf(csrf -> csrf.spa());
        return http.build();
    }

    // Gives existing and seeded employees a password, for demos only
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void setDemoPasswords() {
        if (demoPassword.isBlank()) return;
        String hash = passwordEncoder().encode(demoPassword);
        employees.findAll().stream()
                .filter(e -> e.getPassword() == null)
                .forEach(e -> e.setPassword(hash));
    }
}