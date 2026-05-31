package co.com.base.appservice;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.List;

import org.springframework.boot.ApplicationRunner;

import reactor.core.publisher.Mono;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import co.com.base.postgres.entity.UserEntity;
import co.com.base.postgres.repository.UserR2dbcRepository;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        ServerAuthenticationEntryPoint entryPoint = (exchange, ex) -> {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            byte[] body = ("{\"success\":false,\"url\":\"" +
                    exchange.getRequest().getPath().value() +
                    "\",\"status\":\"UNAUTHORIZED\",\"code\":401,\"data\":null,\"message\":\"Authentication required\",\"timestamp\":\"" +
                    timestamp + "\"}").getBytes();
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        };

        ServerAccessDeniedHandler accessDeniedHandler = (exchange, ex) -> {
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            byte[] body = ("{\"success\":false,\"url\":\"" +
                    exchange.getRequest().getPath().value() +
                    "\",\"status\":\"FORBIDDEN\",\"code\":403,\"data\":null,\"message\":\"Access denied\",\"timestamp\":\"" +
                    timestamp + "\"}").getBytes();
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        };

        return http
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/**").hasAnyRole("USER", "ADMIN")
                        .anyExchange().hasRole("ADMIN")
                )
                .httpBasic(basic -> basic.authenticationEntryPoint(entryPoint))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .cors(Customizer.withDefaults())
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .build();
    }

    @Bean
    public ReactiveUserDetailsService userDetailsService(UserR2dbcRepository userRepo) {
        return username -> userRepo.findByUsername(username)
                .map(user -> User.withUsername(user.getUsername())
                        .password(user.getPassword())
                        .roles(user.getRole())
                        .build());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ApplicationRunner seedUsers(UserR2dbcRepository userRepo, PasswordEncoder encoder) {
        return args -> {
            Mono<Void> seedAdmin = userRepo.findByUsername("admin")
                    .flatMap(existing -> {
                        existing.setRole("ADMIN");
                        existing.setPassword(encoder.encode("admin"));
                        existing.setNew(false);
                        return userRepo.save(existing);
                    })
                    .switchIfEmpty(userRepo.save(UserEntity.builder()
                            .username("admin")
                            .password(encoder.encode("admin"))
                            .role("ADMIN")
                            .enabled(true)
                            .build()))
                    .then();

            Mono<Void> seedUser = userRepo.findByUsername("user")
                    .flatMap(existing -> {
                        existing.setRole("USER");
                        existing.setPassword(encoder.encode("user"));
                        existing.setNew(false);
                        return userRepo.save(existing);
                    })
                    .switchIfEmpty(userRepo.save(UserEntity.builder()
                            .username("user")
                            .password(encoder.encode("user"))
                            .role("USER")
                            .enabled(true)
                            .build()))
                    .then();

            seedAdmin.and(seedUser).block(Duration.ofSeconds(10));
        };
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        return new CorsWebFilter(corsConfigurationSource());
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
