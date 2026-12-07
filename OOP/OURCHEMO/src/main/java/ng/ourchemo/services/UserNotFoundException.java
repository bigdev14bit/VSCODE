package ng.ourchemo.services;

public class UserNotFoundException extends RuntimeException {

	public UserNotFoundException(Integer userId) {
		super("User not found: " + userId);
	}

	public UserNotFoundException(String username) {
		super("User not found: " + username);
	}
}