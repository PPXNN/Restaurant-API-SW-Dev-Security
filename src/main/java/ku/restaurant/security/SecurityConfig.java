package ku.restaurant.security;

import ku.restaurant.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authorization.AuthorizationEventPublisher;
import org.springframework.security.authorization.SpringAuthorizationEventPublisher;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
public class SecurityConfig {

    // Lab 8: name of the HttpOnly cookie that carries the JWT
    public static final String AUTH_COOKIE_NAME = "__Host-token";

    private final UnauthorizedEntryPointJwt unauthorizedHandler;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    private final HandlerExceptionResolver exceptionResolver;

    @Autowired
    public SecurityConfig(UnauthorizedEntryPointJwt unauthorizedHandler,
                          JwtUtil jwtUtil,
                          CustomUserDetailsService userDetailsService,
                          @Qualifier("handlerExceptionResolver")
                          HandlerExceptionResolver exceptionResolver) {
        this.unauthorizedHandler = unauthorizedHandler;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.exceptionResolver = exceptionResolver;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration
    ) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())

            // Disable CSRF (stateless JWT, cookie is SameSite=Strict)
            .csrf(csrf -> csrf.disable())

            // Set session management to stateless
            .sessionManagement(sessionMnt ->
                    sessionMnt.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Set unauthorized requests exception handler
            .exceptionHandling(exceptionHandling ->
                    exceptionHandling.authenticationEntryPoint(unauthorizedHandler))

            // Set permissions on endpoints
            .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                    // Our public endpoints
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/error").permitAll()

                    // Lab 3: Role-based endpoints
                    .requestMatchers(HttpMethod.GET, "/api/restaurants/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/restaurants").hasAnyAuthority("ROLE_ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/restaurants").hasAnyAuthority("ROLE_ADMIN")
                    // "/**" so that DELETE /api/restaurants/{id} is admin-only too
                    .requestMatchers(HttpMethod.DELETE, "/api/restaurants/**").hasAnyAuthority("ROLE_ADMIN")
                    .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")

                    // All other endpoints require authentication
                    .anyRequest().authenticated()
            );

        // Lab 8: JWT from the HttpOnly cookie (Bearer header as fallback)
        // (created here, not as a bean, so it only runs inside the security chain;
        // exceptions go to GlobalExceptionHandler through exceptionResolver)
        http.addFilterBefore(
                new JwtCookieAuthFilter(jwtUtil, userDetailsService, exceptionResolver),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Homework: publish AuthorizationDeniedEvent so that
    // AuthorizationEventListener can log who was denied, with their roles.
    @Bean
    public AuthorizationEventPublisher authorizationEventPublisher(
            ApplicationEventPublisher applicationEventPublisher) {
        return new SpringAuthorizationEventPublisher(applicationEventPublisher);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Recommended values are at least 19 MiB memory, 2 iterations,
        // and 1 parallelism.
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    // Only for the H2 console in the test profile
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers("/h2-console/**");
    }
}
