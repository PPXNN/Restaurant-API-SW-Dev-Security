package ku.restaurant.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import ku.restaurant.service.CustomUserDetailsService;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Lab 8: same JWT validation as JwtAuthFilter, but the token comes from the
 * HttpOnly "__Host-token" cookie. A Bearer header still works as a fallback,
 * which keeps testing with Postman easy.
 *
 * Not a @Component on purpose: SecurityConfig creates it, so Spring Boot does
 * not also register it as a plain servlet filter outside the security chain.
 */
public class JwtCookieAuthFilter extends JwtAuthFilter {

    public JwtCookieAuthFilter(JwtUtil jwtUtils,
                               CustomUserDetailsService userDetailsService,
                               HandlerExceptionResolver exceptionResolver) {
        super(jwtUtils, userDetailsService, exceptionResolver);
    }

    @Override
    protected String extractToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (SecurityConfig.AUTH_COOKIE_NAME.equals(cookie.getName()))
                    return cookie.getValue();
            }
        }
        return super.extractToken(request);
    }
}
