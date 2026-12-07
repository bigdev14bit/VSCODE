package ng.ourchemo.services;

public class UserNotFoundException extends RuntimeException {

	public UserNotFoundException(Integer userId) {
		super("User not found: " + userId);
	}
}