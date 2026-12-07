package ng.ourchemo.services;

import ng.ourchemo.data.dto.CreateUserRequest;
import ng.ourchemo.data.models.User;
import ng.ourchemo.data.models.UserRole;
import ng.ourchemo.data.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserAccountServiceTest {

	private final UserRepository userRepository = mock(UserRepository.class);
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	private final UserAccountService service = new UserAccountService(userRepository, passwordEncoder);

	@Test
	void encodesPasswordAndDefaultsNewAccountsToPharmacist() {
		when(userRepository.findByUsername("pharmacist")).thenReturn(Optional.empty());
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		service.createUser(new CreateUserRequest(" pharmacist ", "secure-password-123", "Staff", null));

		var user = org.mockito.ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(user.capture());
		assertThat(user.getValue().getUsername()).isEqualTo("pharmacist");
		assertThat(user.getValue().getPasswordHash()).isNotEqualTo("secure-password-123");
		assertThat(passwordEncoder.matches("secure-password-123", user.getValue().getPasswordHash())).isTrue();
		assertThat(user.getValue().getRole()).isEqualTo(UserRole.PHARMACIST);
	}

	@Test
	void rejectsPasswordsOutsideBcryptLengthLimitsBeforeSaving() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> service.createUser(new CreateUserRequest("pharmacist", "too-short", null, null)));
		assertThatIllegalArgumentException()
				.isThrownBy(() -> service.createUser(
						new CreateUserRequest("pharmacist", "a".repeat(73), null, null)));

		verify(userRepository, never()).save(any());
	}

	@Test
	void rejectsDuplicateUsernames() {
		when(userRepository.findByUsername("pharmacist")).thenReturn(Optional.of(new User()));

		assertThatThrownBy(() -> service.createUser(
				new CreateUserRequest("pharmacist", "secure-password-123", null, null)))
				.isInstanceOf(UserAlreadyExistsException.class);
		verify(userRepository, never()).save(any());
	}
}