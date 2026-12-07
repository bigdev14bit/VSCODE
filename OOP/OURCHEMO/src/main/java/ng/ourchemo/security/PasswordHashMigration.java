package ng.ourchemo.security;

import ng.ourchemo.data.models.User;
import ng.ourchemo.data.repositories.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PasswordHashMigration implements ApplicationRunner {

	private static final Pattern BCRYPT_HASH = Pattern.compile("\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}");

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public PasswordHashMigration(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(ApplicationArguments args) {
		var usersToUpdate = new ArrayList<User>();
		for (User user : userRepository.findAll()) {
			String storedPassword = user.getPasswordHash();
			if (storedPassword != null && !BCRYPT_HASH.matcher(storedPassword).matches()) {
				user.setPasswordHash(passwordEncoder.encode(storedPassword));
				usersToUpdate.add(user);
			}
		}
		userRepository.saveAll(usersToUpdate);
		userRepository.flush();
	}
}