package ng.ourchemo.data.repositories;

import ng.ourchemo.data.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class UserRepositoryTest {

	@Autowired
	private UserRepository users;

	@Test
	void savesAndFindsUserByUsername() {
		User user = new User();
		user.setUsername("ada");
		user.setPassword("secret");
		user.setFullName("Ada Lovelace");

		users.save(user);

		assertThat(users.findByUsername("ada"))
				.get()
				.extracting(User::getFullName)
				.isEqualTo("Ada Lovelace");
	}

}
