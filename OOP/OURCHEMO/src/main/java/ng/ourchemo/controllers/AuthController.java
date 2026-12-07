package ng.ourchemo.controllers;

import ng.ourchemo.data.dto.CreateUserRequest;
import ng.ourchemo.data.dto.CsrfTokenResponse;
import ng.ourchemo.data.dto.LoginRequest;
import ng.ourchemo.data.dto.UserResponse;
import ng.ourchemo.services.UserAccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final UserAccountService userAccountService;
	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository securityContextRepository;

	public AuthController(
			UserAccountService userAccountService,
			AuthenticationManager authenticationManager,
			SecurityContextRepository securityContextRepository) {
		this.userAccountService = userAccountService;
		this.authenticationManager = authenticationManager;
		this.securityContextRepository = securityContextRepository;
	}

	@GetMapping("/csrf")
	public CsrfTokenResponse csrfToken(CsrfToken csrfToken) {
		return new CsrfTokenResponse(csrfToken.getToken(), csrfToken.getHeaderName());
	}

	@PostMapping("/login")
	public UserResponse login(
			@RequestBody LoginRequest request,
			HttpServletRequest servletRequest,
			HttpServletResponse servletResponse) {
		if (request == null || request.username() == null || request.password() == null) {
			throw new BadCredentialsException("Invalid username or password");
		}

		Authentication authentication = authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
		if (servletRequest.getSession(false) != null) {
			servletRequest.changeSessionId();
		}
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		securityContextRepository.saveContext(context, servletRequest, servletResponse);
		return userAccountService.getCurrentUser(authentication.getName());
	}

	@PostMapping("/users")
	public ResponseEntity<UserResponse> createUser(@RequestBody CreateUserRequest request) {
		UserResponse response = userAccountService.createUser(request);
		return ResponseEntity.created(URI.create("/api/auth/users/" + response.id())).body(response);
	}

	@GetMapping("/me")
	public UserResponse getCurrentUser(Principal principal) {
		return userAccountService.getCurrentUser(principal.getName());
	}
}