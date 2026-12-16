package ku.restaurant;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Self-contained: uses H2 and test secrets, so it does not need .env or Docker
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:testdb",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"jwt.secret=0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
		"db.secret=0123456789abcdef0123456789abcdef",
		"google.clientId=test-client-id"
})
@ActiveProfiles("test")
class RestaurantApplicationTests {

	@Test
	void contextLoads() {
	}

}
