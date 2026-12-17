package com.example.spring;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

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

	private String uniquePhone() {
		int digits = Math.abs(UUID.randomUUID().hashCode()) % 100_000_000;
		return String.format("0%08d", digits);
	}

	private String uniqueAccountName(String prefix) {
		return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
	}

	private long createCustomer(String email) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/customers/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"fullName\":\"Alice Johnson\",\"email\":\"" + email
								+ "\",\"phoneNumber\":\"" + uniquePhone() + "\"}"))
				.andExpect(status().isCreated())
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
	}

	private long createAccount(String accountName, String balance) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/accounts/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"accountName\":\"" + accountName + "\",\"balance\":" + balance + "}"))
				.andExpect(status().isCreated())
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
	}

	@Test
	void createAndGetCustomer() throws Exception {
		String email = uniqueEmail();
		long id = createCustomer(email);

		mockMvc.perform(get("/api/customers/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.email").value(email));

		mockMvc.perform(get("/api/customers"))
				.andExpect(status().isOk());
	}

	@Test
	void duplicateEmailReturnsConflict() throws Exception {
		String email = uniqueEmail();
		createCustomer(email);

		mockMvc.perform(post("/api/customers/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"fullName\":\"Duplicate User\",\"email\":\"" + email
								+ "\",\"phoneNumber\":\"" + uniquePhone() + "\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void validationErrorReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/customers/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"fullName\":\"Al\",\"email\":\"not-an-email\",\"phoneNumber\":\"12345\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.fullName").exists())
				.andExpect(jsonPath("$.errors.email").exists())
				.andExpect(jsonPath("$.errors.phoneNumber").exists());
	}

	@Test
	void updateAndDeleteCustomer() throws Exception {
		String email = uniqueEmail();
		long id = createCustomer(email);
		String newEmail = uniqueEmail();

		mockMvc.perform(patch("/api/customers/" + id + "/update")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"fullName\":\"Alice Smith\",\"email\":\"" + newEmail
								+ "\",\"phoneNumber\":\"" + uniquePhone() + "\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Alice Smith"))
				.andExpect(jsonPath("$.email").value(newEmail));

		mockMvc.perform(delete("/api/customers/" + id + "/delete"))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/customers/" + id))
				.andExpect(status().isNotFound());
	}

	@Test
	void createAndUpdateAccount() throws Exception {
		long id = createAccount(uniqueAccountName("savings"), "0.00");

		mockMvc.perform(get("/api/accounts/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(0.00));

		mockMvc.perform(put("/api/accounts/" + id + "/update")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"accountName\":\"" + uniqueAccountName("checking")
								+ "\",\"balance\":150.75}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(150.75));

		mockMvc.perform(get("/api/accounts"))
				.andExpect(status().isOk());
	}

	@Test
	void deleteAccountWithBalanceIsRejectedAndZeroBalanceSucceeds() throws Exception {
		long withBalance = createAccount(uniqueAccountName("has-money"), "10.00");
		mockMvc.perform(delete("/api/accounts/" + withBalance + "/delete"))
				.andExpect(status().isBadRequest());

		long emptyAccount = createAccount(uniqueAccountName("empty"), "0.00");
		mockMvc.perform(delete("/api/accounts/" + emptyAccount + "/delete"))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/accounts/" + emptyAccount))
				.andExpect(status().isNotFound());
	}

	@Test
	void duplicateAccountNameReturnsConflict() throws Exception {
		String name = uniqueAccountName("dup-account");
		createAccount(name, "0.00");

		mockMvc.perform(post("/api/accounts/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"accountName\":\"" + name + "\",\"balance\":0.00}"))
				.andExpect(status().isConflict());
	}

	@Test
	void notFoundReturns404() throws Exception {
		mockMvc.perform(get("/api/customers/999999"))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/api/accounts/999999"))
				.andExpect(status().isNotFound());
	}
}
