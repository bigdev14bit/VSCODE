package ng.ourchemo.security;

import ng.ourchemo.data.dto.AddStockRequest;
import ng.ourchemo.data.dto.CreateDrugRequest;
import ng.ourchemo.data.dto.CreateUserRequest;
import ng.ourchemo.data.dto.UserResponse;
import ng.ourchemo.data.models.UserRole;
import ng.ourchemo.data.repositories.UserRepository;
import ng.ourchemo.services.DrugInventoryService;
import ng.ourchemo.services.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {

	private static final String ADMIN_PASSWORD = "admin-password-123";
	private static final String PHARMACIST_PASSWORD = "pharmacist-password-123";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserAccountService userAccountService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private DrugInventoryService inventoryService;

	private UserResponse admin;
	private UserResponse pharmacist;

	@BeforeEach
	void setUp() {
		admin = userAccountService.createUser(
				new CreateUserRequest("security-admin", ADMIN_PASSWORD, "Admin", UserRole.ADMIN));
		pharmacist = userAccountService.createUser(
				new CreateUserRequest("security-pharmacist", PHARMACIST_PASSWORD, "Pharmacist", UserRole.PHARMACIST));
	}

	@Test
	void requiresAuthenticationAndRestrictsDrugCreationToAdmins() throws Exception {
		mockMvc.perform(get("/api/drugs"))
				.andExpect(status().isUnauthorized());

		AuthenticatedSession pharmacistSession = login("security-pharmacist", PHARMACIST_PASSWORD);
		mockMvc.perform(get("/api/drugs").with(pharmacistSession.request()))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/drugs")
					.with(pharmacistSession.request())
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"name":"Paclitaxel","brand":"Pfizer","sellingPrice":1200}
						"""))
				.andExpect(status().isForbidden());

		AuthenticatedSession adminSession = login("security-admin", ADMIN_PASSWORD);
		mockMvc.perform(post("/api/drugs")
					.with(adminSession.request())
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"name":"Paclitaxel","brand":"Pfizer","sellingPrice":1200}
						"""))
				.andExpect(status().isCreated());
	}

	@Test
	void storesOnlyHashedPasswordsAndReturnsCurrentAccountWithoutCredentials() throws Exception {
		String storedPassword = userRepository.findByUsername("security-pharmacist")
				.orElseThrow().getPasswordHash();
		assertThat(storedPassword).isNotEqualTo(PHARMACIST_PASSWORD);
		assertThat(passwordEncoder.matches(PHARMACIST_PASSWORD, storedPassword)).isTrue();

		AuthenticatedSession session = login("security-pharmacist", PHARMACIST_PASSWORD);
		mockMvc.perform(get("/api/auth/me").with(session.request()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(pharmacist.id()))
				.andExpect(jsonPath("$.username").value("security-pharmacist"))
				.andExpect(jsonPath("$.role").value("PHARMACIST"))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
	}

	@Test
	void rejectsInvalidLoginAndRequiresCsrfForStateChangingRequests() throws Exception {
		CsrfCredentials csrf = fetchCsrf();
		mockMvc.perform(post("/api/auth/login")
					.cookie(csrf.cookie())
					.header(csrf.headerName(), csrf.token())
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"username":"security-pharmacist","password":"incorrect-password"}
						"""))
				.andExpect(status().isUnauthorized());

		AuthenticatedSession adminSession = login("security-admin", ADMIN_PASSWORD);
		mockMvc.perform(post("/api/drugs")
					.session(adminSession.session())
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"name":"Paclitaxel","brand":"Pfizer","sellingPrice":1200}
						"""))
				.andExpect(status().isForbidden());
	}

	@Test
	void logoutInvalidatesTheAuthenticatedSession() throws Exception {
		AuthenticatedSession session = login("security-pharmacist", PHARMACIST_PASSWORD);

		mockMvc.perform(post("/api/auth/logout").with(session.request()))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/auth/me").session(session.session()))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void derivesDispenseAttributionFromAuthenticatedAccountInsteadOfRequestBody() throws Exception {
		Integer drugId = createDrugWithStock();

		mockMvc.perform(post("/api/drugs/{drugId}/dispenses", drugId)
					.with(login("security-pharmacist", PHARMACIST_PASSWORD).request())
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"quantity":1,"dispensedByUserId":%d}
						""".formatted(admin.id())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dispensedByUserId").value(pharmacist.id()));
	}

	@Test
	void onlyAdminsCanCreateUserAccounts() throws Exception {
		String request = """
			{"username":"new-pharmacist","password":"new-pharmacist-password","fullName":"New Pharmacist","role":"PHARMACIST"}
			""";

		mockMvc.perform(post("/api/auth/users")
					.with(login("security-pharmacist", PHARMACIST_PASSWORD).request())
					.contentType(MediaType.APPLICATION_JSON)
					.content(request))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/auth/users")
					.with(login("security-admin", ADMIN_PASSWORD).request())
					.contentType(MediaType.APPLICATION_JSON)
					.content(request))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.username").value("new-pharmacist"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	private Integer createDrugWithStock() {
		var drug = inventoryService.createDrug(new CreateDrugRequest("Dispense test drug", "Test brand", 100));
		inventoryService.addStock(drug.drugId(), new AddStockRequest(
				2, 50, LocalDate.now(), YearMonth.now().plusMonths(3)));
		return drug.drugId();
	}

	private AuthenticatedSession login(String username, String password) throws Exception {
		CsrfCredentials csrf = fetchCsrf();
		MvcResult result = mockMvc.perform(post("/api/auth/login")
					.cookie(csrf.cookie())
					.header(csrf.headerName(), csrf.token())
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
						{"username":"%s","password":"%s"}
						""".formatted(username, password)))
				.andExpect(status().isOk())
				.andReturn();
		return new AuthenticatedSession((MockHttpSession) result.getRequest().getSession(false), csrf);
	}

	private CsrfCredentials fetchCsrf() throws Exception {
		MvcResult result = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
		Matcher matcher = Pattern.compile("\\\"token\\\":\\\"([^\\\"]+)\\\"")
				.matcher(result.getResponse().getContentAsString());
		assertThat(cookie).isNotNull();
		assertThat(matcher.find()).isTrue();
		return new CsrfCredentials(cookie, matcher.group(1), "X-XSRF-TOKEN");
	}

	private record CsrfCredentials(Cookie cookie, String token, String headerName) {
	}

	private record AuthenticatedSession(MockHttpSession session, CsrfCredentials csrf) {

		private RequestPostProcessor request() {
			return request -> {
				request.setSession(session);
				request.setCookies(csrf.cookie());
				request.addHeader(csrf.headerName(), csrf.token());
				return request;
			};
		}
	}
}