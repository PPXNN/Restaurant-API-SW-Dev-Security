package ku.restaurant.listener;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Homework: log access control (authorization) decisions.
 * Each denied request is logged with the user's name and roles, so we can
 * see e.g. a ROLE_USER trying to POST a restaurant.
 * (Requires the AuthorizationEventPublisher bean in SecurityConfig.)
 */
@Component
public class AuthorizationEventListener {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthorizationEventListener.class);

    @EventListener
    public void onDenied(AuthorizationDeniedEvent<?> event) {
        Authentication authentication = event.getAuthentication().get();

        String username = authentication != null ? authentication.getName() : "unknown";
        String roles = authentication == null ? "" : authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .collect(Collectors.joining(", "));

        String target = event.getSource() instanceof HttpServletRequest request
                ? request.getMethod() + " " + request.getRequestURI()
                : String.valueOf(event.getSource());

        logger.warn("Access DENIED for {} with roles [{}] to {}", username, roles, target);
    }
}
