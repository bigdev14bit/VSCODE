package ng.ourchemo.data.repositories;

import ng.ourchemo.data.models.User;
import ng.ourchemo.security.PasswordHashMigration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class UserRepositoryTest {

	@Autowired
	private UserRepository users;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private PasswordHashMigration passwordHashMigration;

	@Test
	void savesAndFindsUserByUsername() {
		User user = new User();
		user.setUsername("ada");
		user.setPasswordHash(passwordEncoder.encode("secret"));
		user.setFullName("Ada Lovelace");

		users.save(user);

		assertThat(users.findByUsername("ada"))
				.get()
				.extracting(User::getFullName)
				.isEqualTo("Ada Lovelace");
	}

	@Test
	void upgradesExistingPlaintextPasswordsBeforeAuthentication() {
		User legacyUser = new User();
		legacyUser.setUsername("legacy-user");
		legacyUser.setPasswordHash("legacy-password");
		users.saveAndFlush(legacyUser);

		passwordHashMigration.run(new DefaultApplicationArguments());

		String migratedPassword = users.findByUsername("legacy-user").orElseThrow().getPasswordHash();
		assertThat(migratedPassword).isNotEqualTo("legacy-password");
		assertThat(passwordEncoder.matches("legacy-password", migratedPassword)).isTrue();
	}

}
