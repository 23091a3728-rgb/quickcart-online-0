package com.quickcart.config;

import com.quickcart.security.*;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, TokenService tokens) throws Exception {
        // CSRF is off because the token travels in a header, never in a cookie.
        http.csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .addFilterBefore(new TokenFilter(tokens), UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(a -> a
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/api/health", "/ws").permitAll()
                .requestMatchers("/api/notifications").hasAnyRole("CUSTOMER", "OWNER")
                .requestMatchers(HttpMethod.GET, "/", "/*.html", "/js/**", "/css/**", "/favicon.ico", "/api/shops/*").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/customers/register", "/api/customers/login",
                        "/api/owners/register", "/api/owners/login", "/api/employees/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/shops/*/products", "/api/products/*").permitAll()
                .requestMatchers("/api/cart", "/api/cart/**").hasRole("CUSTOMER")
                .requestMatchers("/api/products", "/api/products/*", "/api/owners/shops").hasRole("OWNER")
                .requestMatchers("/api/orders/shop", "/api/orders/*/accept", "/api/orders/*/reject",
                        "/api/orders/*/assign").hasRole("OWNER")
                .requestMatchers("/api/employees/orders", "/api/employees/orders/**", "/api/orders/*/ready").hasRole("EMPLOYEE")
                .requestMatchers("/api/employees", "/api/employees/*").hasRole("OWNER")
                .requestMatchers(HttpMethod.POST, "/api/orders/verify-qr").hasRole("EMPLOYEE")
                .requestMatchers(HttpMethod.PUT, "/api/orders/*/complete").hasRole("EMPLOYEE")
                .requestMatchers("/api/orders", "/api/orders/*", "/api/orders/*/qr").hasRole("CUSTOMER")
                .requestMatchers("/api/customers/profile").hasRole("CUSTOMER")
                .requestMatchers(HttpMethod.POST, "/api/shops", "/api/employees").hasRole("OWNER")
                .requestMatchers("/api/auth/logout").authenticated()
                .anyRequest().denyAll());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Stops Spring creating its default user and generated password. */
    @Bean
    UserDetailsService noDefaultUser() {
        return name -> {
            throw new UsernameNotFoundException(name);
        };
    }
}
