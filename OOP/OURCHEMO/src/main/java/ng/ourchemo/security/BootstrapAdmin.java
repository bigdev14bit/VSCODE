package ng.ourchemo.security;

import ng.ourchemo.data.dto.CreateUserRequest;
import ng.ourchemo.data.models.UserRole;
import ng.ourchemo.data.repositories.UserRepository;
import ng.ourchemo.services.UserAccountService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class BootstrapAdmin implements ApplicationRunner {

	private final String username;
	private final String password;
	private final UserRepository userRepository;
	private final UserAccountService userAccountService;

	public BootstrapAdmin(
			@Value("${ourchemo.bootstrap-admin.username:}") String username,
			@Value("${ourchemo.bootstrap-admin.password:}") String password,
			UserRepository userRepository,
			UserAccountService userAccountService) {
		this.username = username;
		this.password = password;
		this.userRepository = userRepository;
		this.userAccountService = userAccountService;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (username.isBlank() && password.isBlank()) {
			return;
		}
		if (username.isBlank() || password.isBlank()) {
			throw new IllegalStateException("Both bootstrap administrator username and password must be configured");
		}

		var existingUser = userRepository.findByUsername(username.strip());
		if (existingUser.isPresent()) {
			if (existingUser.get().getRole() != UserRole.ADMIN) {
				throw new IllegalStateException("Configured bootstrap administrator account is not an administrator");
			}
			return;
		}

		userAccountService.createUser(new CreateUserRequest(
				username, password, "System administrator", UserRole.ADMIN));
	}
}