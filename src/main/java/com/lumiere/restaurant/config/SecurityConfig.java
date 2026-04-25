package com.lumiere.restaurant.config;

import com.lumiere.restaurant.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Spring Security configuration for the Lumière system.
 *
 * <p>Role-based URL access control:
 * <ul>
 *   <li>/admin/**         — ADMIN only</li>
 *   <li>/staff/kitchen/** — KITCHEN, ADMIN</li>
 *   <li>/staff/waiter/**  — WAITER, ADMIN</li>
 *   <li>/api/**           — KITCHEN, WAITER, ADMIN</li>
 *   <li>/customer/**      — Public (QR session token based)</li>
 *   <li>/login, /logout   — Public</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/customer/**"))
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                // Static resources - always public
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                // Customer pages - public (secured by QR session token in controller)
                .requestMatchers("/customer/**").permitAll()
                // Auth pages - public
                .requestMatchers("/login", "/logout").permitAll()
                // Role-based access
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/staff/kitchen/**").hasAnyRole("KITCHEN", "ADMIN")
                .requestMatchers("/staff/waiter/**").hasAnyRole("WAITER", "ADMIN")
                .requestMatchers("/api/**").hasAnyRole("KITCHEN", "WAITER", "ADMIN")
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/dashboard-redirect", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .sessionManagement(session -> session
                .maximumSessions(1)
            )
            .exceptionHandling(ex -> ex
                .accessDeniedHandler((request, response, denied) -> {
                    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                    String redirect = "/login";
                    if (auth != null) {
                        for (GrantedAuthority authority : auth.getAuthorities()) {
                            if ("ROLE_KITCHEN".equals(authority.getAuthority())) {
                                redirect = "/staff/kitchen"; break;
                            }
                            if ("ROLE_WAITER".equals(authority.getAuthority())) {
                                redirect = "/staff/waiter"; break;
                            }
                        }
                    }
                    response.sendRedirect(request.getContextPath() + redirect);
                })
            );

        return http.build();
    }
}
