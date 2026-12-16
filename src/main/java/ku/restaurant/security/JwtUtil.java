package ku.restaurant.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Homework: this class no longer catches JWT exceptions and prints them.
 * Invalid tokens throw the jjwt exceptions (ExpiredJwtException,
 * MalformedJwtException, SignatureException, UnsupportedJwtException, ...)
 * and GlobalExceptionHandler turns each of them into a 401 response and logs it.
 */
@Component
public class JwtUtil {

    // Key: token -> value: username (Lab 8: logout invalidates tokens).
    // In production these would live in a shared store such as Redis.
    private final Map<String, String> tokenStore = new ConcurrentHashMap<>();

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private int jwtExpirationMs;

    private SecretKey key;

    // Initializes the key once, after jwtSecret is injected
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    // Generate JWT token
    public String generateToken(String username) {
        String token = Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
        tokenStore.put(token, username);
        return token;
    }

    // Get username from JWT token (throws a JwtException if the token is invalid)
    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith(key).build()
                .parseSignedClaims(token)
                .getPayload().getSubject();
    }

    /**
     * Validate JWT token. Returns true for a valid token and throws otherwise:
     * the exception is handled by GlobalExceptionHandler.
     */
    public boolean validateJwtToken(String token) {
        Jwts.parser()
                .verifyWith(key).build()
                .parseSignedClaims(token);

        // Signed by us, but logged out (or issued before a restart)
        if (!tokenStore.containsKey(token))
            throw new JwtException("JWT token has been revoked");

        return true;
    }

    public void invalidateToken(String token) {
        tokenStore.remove(token);
    }

    public int getExpirationSeconds() {
        return jwtExpirationMs / 1000;
    }
}
