package ku.restaurant.service;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import ku.restaurant.dto.SignupRequest;
import ku.restaurant.entity.User;
import ku.restaurant.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class UserService {

    public static final String PROVIDER_LOCAL = "LOCAL";
    public static final String PROVIDER_GOOGLE = "GOOGLE";

    private UserRepository userRepository;
    private PasswordEncoder encoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public User findByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null)
            throw new EntityNotFoundException("User not found");
        return user;
    }

    // Homework (optional): throw EntityExistsException instead of
    // checking in the controller. GlobalExceptionHandler turns it into 400.
    public void createUser(SignupRequest request) {
        if (userExists(request.getUsername()))
            throw new EntityExistsException("Username is already taken");

        User dao = new User();
        dao.setUsername(request.getUsername());
        dao.setPassword(encoder.encode(request.getPassword()));
        dao.setName(request.getName());
        dao.setRole("ROLE_USER");
        dao.setProvider(PROVIDER_LOCAL);
        dao.setCreatedAt(Instant.now());

        userRepository.save(dao);
    }

    // Lab 9: find a Google user, or create one on first login.
    public User findOrCreateGoogleUser(String email, String name) {
        User user = userRepository.findByUsername(email);

        if (user == null) {
            User dao = new User();
            dao.setUsername(email);
            dao.setName(name);
            // Spring's User needs a non-empty password. It is never used for
            // Google accounts, so use a random value nobody knows.
            dao.setPassword(encoder.encode(UUID.randomUUID().toString()));
            dao.setRole("ROLE_USER");
            dao.setProvider(PROVIDER_GOOGLE);
            dao.setCreatedAt(Instant.now());
            return userRepository.save(dao);
        }

        // Do not let a Google login take over an account that was
        // registered with a username/password under the same name.
        if (!PROVIDER_GOOGLE.equals(user.getProvider()))
            throw new EntityExistsException(
                    "An account with this username already exists");

        return user;
    }
}
