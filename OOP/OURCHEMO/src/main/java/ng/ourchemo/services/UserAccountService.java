package ng.ourchemo.services;

import ng.ourchemo.data.dto.CreateUserRequest;
import ng.ourchemo.data.dto.UserResponse;
import ng.ourchemo.data.models.User;
import ng.ourchemo.data.models.UserRole;
import ng.ourchemo.data.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class UserAccountService {

	private static final int MIN_PASSWORD_LENGTH = 12;
	private static final int MAX_BCRYPT_PASSWORD_BYTES = 72;

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserAccountService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public UserResponse createUser(CreateUserRequest request) {
		if (request == null || request.username() == null || request.password() == null) {
			throw new IllegalArgumentException("Username and password are required");
		}

		String username = request.username().strip();
		if (!username.matches("[A-Za-z0-9._-]{3,64}")) {
			throw new IllegalArgumentException(
					"Username must be 3-64 characters and contain only letters, numbers, '.', '_' or '-'");
		}

		int passwordBytes = request.password().getBytes(StandardCharsets.UTF_8).length;
		if (request.password().length() < MIN_PASSWORD_LENGTH || request.password().isBlank()) {
			throw new IllegalArgumentException("Password must be at least 12 characters");
		}
		if (passwordBytes > MAX_BCRYPT_PASSWORD_BYTES) {
			throw new IllegalArgumentException("Password is too long");
		}
		if (userRepository.findByUsername(username).isPresent()) {
			throw new UserAlreadyExistsException(username);
		}

		User user = new User();
		user.setUsername(username);
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setFullName(request.fullName() == null || request.fullName().isBlank()
				? null
				: request.fullName().strip());
		user.setRole(request.role() == null ? UserRole.PHARMACIST : request.role());
		return toResponse(userRepository.save(user));
	}

	@Transactional(readOnly = true)
	public UserResponse getCurrentUser(String username) {
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new UserNotFoundException(username));
		return toResponse(user);
	}

	private UserResponse toResponse(User user) {
		return new UserResponse(user.getId(), user.getUsername(), user.getFullName(), user.getRole());
	}
}