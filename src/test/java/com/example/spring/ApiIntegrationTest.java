package com.example.spring;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	private String uniqueEmail() {
		return "user-" + UUID.randomUUID() + "@example.com";
	}

	private void register(String email, String password) throws Exception {
		mockMvc.perform(post("/api/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"fullName\":\"Test User\",\"email\":\"" + email
								+ "\",\"password\":\"" + password + "\"}"))
				.andExpect(status().isCreated());
	}

	private String login(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
				.andExpect(status().isOk())
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString())
				.get("token").asText();
	}

	private long ownCustomerId(String token) throws Exception {
		MvcResult result = mockMvc.perform(get("/api/customers")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
		return body.get(0).get("id").asLong();
	}

	@Test
	void registerReturnsCreated() throws Exception {
		String email = uniqueEmail();
		mockMvc.perform(post("/api/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"fullName\":\"New User\",\"email\":\"" + email
								+ "\",\"password\":\"password123\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value(email));
	}

	@Test
	void duplicateEmailReturnsConflict() throws Exception {
		String email = uniqueEmail();
		register(email, "password123");
		mockMvc.perform(post("/api/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"fullName\":\"Dup\",\"email\":\"" + email
								+ "\",\"password\":\"password123\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void loginWithWrongPasswordReturns401() throws Exception {
		String email = uniqueEmail();
		register(email, "password123");
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"password\":\"wrong-password\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void protectedEndpointWithoutTokenReturns401() throws Exception {
		mockMvc.perform(get("/api/customers"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userCannotAccessAnotherUsersAccount() throws Exception {
		String emailA = uniqueEmail();
		String emailB = uniqueEmail();
		register(emailA, "password123");
		register(emailB, "password123");
		String tokenA = login(emailA, "password123");
		String tokenB = login(emailB, "password123");

		long customerIdA = ownCustomerId(tokenA);
		MvcResult createResult = mockMvc.perform(post("/api/accounts")
						.header("Authorization", "Bearer " + tokenA)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"accountName\":\"acc-a\",\"customerId\":" + customerIdA + "}"))
				.andExpect(status().isCreated())
				.andReturn();
		long accountId = objectMapper.readTree(createResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(get("/api/accounts/" + accountId)
						.header("Authorization", "Bearer " + tokenB))
				.andExpect(status().isNotFound());
	}

	@Test
	void depositAndHistoryWork() throws Exception {
		String email = uniqueEmail();
		register(email, "password123");
		String token = login(email, "password123");
		long customerId = ownCustomerId(token);

		MvcResult accResult = mockMvc.perform(post("/api/accounts")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"accountName\":\"acc-1\",\"customerId\":" + customerId + "}"))
				.andExpect(status().isCreated())
				.andReturn();
		long accountId = objectMapper.readTree(accResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(post("/api/accounts/" + accountId + "/deposit")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":25.50}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.type").value("DEPOSIT"))
				.andExpect(jsonPath("$.balanceAfter").value(25.50));

		mockMvc.perform(get("/api/accounts/" + accountId + "/transactions?page=0&size=10")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1));
	}

	@Test
	void frozenAccountRejectsDepositUntilUnfrozen() throws Exception {
		String email = uniqueEmail();
		register(email, "password123");
		String token = login(email, "password123");
		long customerId = ownCustomerId(token);

		MvcResult accResult = mockMvc.perform(post("/api/accounts")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"accountName\":\"acc-freeze\",\"customerId\":" + customerId + "}"))
				.andExpect(status().isCreated())
				.andReturn();
		long accountId = objectMapper.readTree(accResult.getResponse().getContentAsString())
				.get("id").asLong();

		mockMvc.perform(post("/api/accounts/" + accountId + "/freeze")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("FROZEN"));

		mockMvc.perform(post("/api/accounts/" + accountId + "/deposit")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":10.00}"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/accounts/" + accountId + "/unfreeze")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ACTIVE"));

		mockMvc.perform(post("/api/accounts/" + accountId + "/deposit")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":10.00}"))
				.andExpect(status().isOk());
	}
}
