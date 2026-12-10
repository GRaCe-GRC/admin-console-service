package io.github.gracegrc.adminconsoleservice.boot.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import io.github.gracegrc.adminconsoleservice.boot.RegulatoryApiConfig;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;
import java.io.IOException;
import java.net.ConnectException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@RestClientTest(RegulatoryApiClient.class)
@Import(RegulatoryApiConfig.class)
@TestPropertySource(properties = "regulatory-api.base-url=http://regulatory.test")
class RegulatoryApiClientTest {

	private static final UUID AUTHORITY_ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	private static final UUID FRAMEWORK_ID = UUID.fromString("8a1b2c3d-4e5f-4a6b-9c7d-0e1f2a3b4c5d");

	private static final UUID FILE_ID = UUID.fromString("9b2c3d4e-5f60-4b7c-8d9e-1f2a3b4c5d6e");

	private static final UUID REQUIREMENT_ID = UUID.fromString("5d6e7f80-1a2b-4c3d-8e4f-5a6b7c8d9e0f");

	private static final RegulatoryApiFileUpdateRequestDto FILE_REQUEST = new RegulatoryApiFileUpdateRequestDto(
			"DORA", "https://eur-lex.europa.eu/eli/reg/2022/2554/oj", "OJ L 333", LocalDate.parse("2022-12-27"));

	@Autowired
	private RegulatoryApiClient client;

	@Autowired
	private MockRestServiceServer server;

	@AfterEach
	void verifyAllRequestsWereMade() {
		server.verify();
	}

	@Test
	void updateAuthorityPutsEveryField() {
		server.expect(requestTo("http://regulatory.test/api/v1/authorities/" + AUTHORITY_ID))
			.andExpect(method(HttpMethod.PUT))
			.andExpect(content().json("{\"name\":\"EBA\",\"jurisdiction\":\"EU\",\"enabled\":false}", true))
			.andRespond(withSuccess("{\"id\":\"" + AUTHORITY_ID + "\",\"name\":\"EBA\"}", MediaType.APPLICATION_JSON));

		client.updateAuthority(AUTHORITY_ID, new RegulatoryApiAuthorityUpdateRequestDto("EBA", "EU", false));
	}

	@Test
	void updateAuthorityWithADuplicateNameKeepsTheConflict() {
		String problem = "{\"status\":409,\"detail\":\"An authority named 'EBA' already exists\"}";
		server.expect(requestTo("http://regulatory.test/api/v1/authorities/" + AUTHORITY_ID))
			.andExpect(method(HttpMethod.PUT))
			.andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem));

		assertThatThrownBy(
				() -> client.updateAuthority(AUTHORITY_ID, new RegulatoryApiAuthorityUpdateRequestDto("EBA", "EU", true)))
			.isInstanceOfSatisfying(HttpClientErrorException.class, ex -> {
				assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
				assertThat(ex.getResponseBodyAsString()).isEqualTo(problem);
			});
	}

	@Test
	void updateFrameworkPutsEveryField() {
		server.expect(requestTo("http://regulatory.test/api/v1/frameworks/" + FRAMEWORK_ID))
			.andExpect(method(HttpMethod.PUT))
			.andExpect(content().json("{\"name\":\"Digital Operational Resilience Act\",\"shortName\":\"DORA\","
					+ "\"citation\":null,\"enabled\":true}", true))
			.andRespond(withSuccess());

		client.updateFramework(FRAMEWORK_ID,
				new RegulatoryApiFrameworkUpdateRequestDto("Digital Operational Resilience Act", "DORA", null, true));
	}

	@Test
	void updateFrameworkWhenTheApiFailsIsThrownAsAnInvalidResponseOfTheRegulatoryApi() {
		server.expect(requestTo("http://regulatory.test/api/v1/frameworks/" + FRAMEWORK_ID))
			.andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

		assertThatThrownBy(() -> client.updateFramework(FRAMEWORK_ID,
				new RegulatoryApiFrameworkUpdateRequestDto("DORA", null, null, true)))
			.isExactlyInstanceOf(RestClientException.class)
			.hasMessage("The regulatory API returned 503");
	}

	@Test
	void updateFilePutsEveryField() {
		server.expect(requestTo("http://regulatory.test/api/v1/files/" + FILE_ID))
			.andExpect(method(HttpMethod.PUT))
			.andExpect(content().json("{\"title\":\"DORA\",\"sourceUrl\":\"https://eur-lex.europa.eu/eli/reg/2022/2554/oj\","
					+ "\"versionLabel\":\"OJ L 333\",\"publicationDate\":\"2022-12-27\"}", true))
			.andRespond(withSuccess("{\"id\":\"" + FILE_ID + "\",\"title\":\"DORA\"}", MediaType.APPLICATION_JSON));

		client.updateFile(FILE_ID, FILE_REQUEST);
	}

	@Test
	void updateFileSendsTheClearedFieldsAsNull() {
		server.expect(requestTo("http://regulatory.test/api/v1/files/" + FILE_ID))
			.andExpect(method(HttpMethod.PUT))
			.andExpect(content().json("{\"title\":\"DORA\",\"sourceUrl\":null,\"versionLabel\":null,"
					+ "\"publicationDate\":null}", true))
			.andRespond(withSuccess());

		client.updateFile(FILE_ID, new RegulatoryApiFileUpdateRequestDto("DORA", null, null, null));
	}

	@Test
	void findRequirementByIdReturnsTheRequirement() {
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID))
			.andExpect(method(HttpMethod.GET))
			.andRespond(withSuccess("{\"id\":\"" + REQUIREMENT_ID + "\",\"fileId\":\"" + FILE_ID + "\","
					+ "\"parentRequirementId\":null,\"provisionRef\":\"Art. 5\",\"heading\":\"Governance\","
					+ "\"text\":null,\"status\":\"PENDING\",\"reviewedBy\":\"admin-console\","
					+ "\"reviewedAt\":\"2026-10-02T09:00:00Z\",\"reviewComment\":\"Reopened\","
					+ "\"createdAt\":\"2026-10-01T10:15:30Z\",\"createdBy\":\"admin-console\"}",
					MediaType.APPLICATION_JSON));

		assertThat(client.findRequirementById(REQUIREMENT_ID)).isEqualTo(new RegulatoryApiRequirementResponseDto(
				REQUIREMENT_ID, FILE_ID, null, "Art. 5", "Governance", null, Instant.parse("2026-10-01T10:15:30Z"),
				"admin-console", UpstreamReviewStatus.PENDING, "admin-console", Instant.parse("2026-10-02T09:00:00Z"),
				"Reopened"));
	}

	@Test
	void findRequirementByIdForAnUnknownIdKeepsTheNotFound() {
		String problem = "{\"status\":404,\"detail\":\"Requirement " + REQUIREMENT_ID + " not found\"}";
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID))
			.andExpect(method(HttpMethod.GET))
			.andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem));

		assertThatThrownBy(() -> client.findRequirementById(REQUIREMENT_ID))
			.isInstanceOfSatisfying(HttpClientErrorException.class, ex -> {
				assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
				assertThat(ex.getResponseBodyAsString()).isEqualTo(problem);
			});
	}

	@Test
	void findRequirementByIdWhenTheApiIsUnreachableIsThrownAsUnavailable() {
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID))
			.andRespond(withException(new ConnectException("Connection refused")));

		assertThatThrownBy(() -> client.findRequirementById(REQUIREMENT_ID))
			.isExactlyInstanceOf(RestClientException.class)
			.hasMessage("The regulatory API is unavailable");
	}

	@Test
	void updateRequirementPutsEveryField() {
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID))
			.andExpect(method(HttpMethod.PUT))
			.andExpect(content().json("{\"provisionRef\":\"Art. 5(2)\",\"heading\":\"Governance\","
					+ "\"text\":\"Financial entities shall...\"}", true))
			.andRespond(withSuccess("{\"id\":\"" + REQUIREMENT_ID + "\",\"provisionRef\":\"Art. 5(2)\"}",
					MediaType.APPLICATION_JSON));

		client.updateRequirement(REQUIREMENT_ID,
				new RegulatoryApiRequirementUpdateRequestDto("Art. 5(2)", "Governance", "Financial entities shall..."));
	}

	@Test
	void updateRequirementSendsTheClearedFieldsAsNull() {
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID))
			.andExpect(method(HttpMethod.PUT))
			.andExpect(content().json("{\"provisionRef\":\"Art. 5\",\"heading\":null,\"text\":null}", true))
			.andRespond(withSuccess());

		client.updateRequirement(REQUIREMENT_ID, new RegulatoryApiRequirementUpdateRequestDto("Art. 5", null, null));
	}

	@Test
	void updateRequirementWithADuplicateProvisionKeepsTheConflict() {
		String problem = "{\"status\":409,\"detail\":\"A requirement with provision reference 'Art. 5' already exists"
				+ " in file " + FILE_ID + "\"}";
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID))
			.andExpect(method(HttpMethod.PUT))
			.andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem));

		assertThatThrownBy(() -> client.updateRequirement(REQUIREMENT_ID,
				new RegulatoryApiRequirementUpdateRequestDto("Art. 5", null, null)))
			.isInstanceOfSatisfying(HttpClientErrorException.class, ex -> {
				assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
				assertThat(ex.getResponseBodyAsString()).isEqualTo(problem);
			});
	}

	@Test
	void updateRequirementWhenTheApiFailsIsThrownAsAnInvalidResponseOfTheRegulatoryApi() {
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID))
			.andRespond(withServerError());

		assertThatThrownBy(() -> client.updateRequirement(REQUIREMENT_ID,
				new RegulatoryApiRequirementUpdateRequestDto("Art. 5", null, null)))
			.isExactlyInstanceOf(RestClientException.class)
			.hasMessage("The regulatory API returned 500");
	}

	@Test
	void findRequirementByIdReadsAStatusItDoesNotKnowAsUnknown() {
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID))
			.andRespond(withSuccess("{\"id\":\"" + REQUIREMENT_ID + "\",\"status\":\"ESCALATED\"}",
					MediaType.APPLICATION_JSON));

		assertThat(client.findRequirementById(REQUIREMENT_ID).status()).isEqualTo(UpstreamReviewStatus.UNKNOWN);
	}

	@Test
	void reviewRequirementPutsTheReview() {
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID + "/review"))
			.andExpect(method(HttpMethod.PUT))
			.andExpect(content().json(
					"{\"status\":\"APPROVED\",\"reviewedBy\":\"admin-console\",\"comment\":\"Checked\"}", true))
			.andRespond(withSuccess("{\"id\":\"" + REQUIREMENT_ID + "\",\"status\":\"APPROVED\"}",
					MediaType.APPLICATION_JSON));

		client.reviewRequirement(REQUIREMENT_ID,
				new RegulatoryApiRequirementReviewRequestDto(UpstreamReviewStatus.APPROVED, "admin-console", "Checked"));
	}

	@Test
	void reviewRequirementWithTheCurrentStatusKeepsTheConflict() {
		String problem = "{\"status\":409,\"detail\":\"Requirement " + REQUIREMENT_ID + " is already APPROVED.\"}";
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID + "/review"))
			.andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem));

		assertThatThrownBy(() -> client.reviewRequirement(REQUIREMENT_ID,
				new RegulatoryApiRequirementReviewRequestDto(UpstreamReviewStatus.APPROVED, "admin-console", null)))
			.isInstanceOfSatisfying(HttpClientErrorException.class, ex -> {
				assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
				assertThat(ex.getResponseBodyAsString()).isEqualTo(problem);
			});
	}

	@Test
	void reviewRequirementWhenTheApiFailsIsThrownAsAnInvalidResponseOfTheRegulatoryApi() {
		server.expect(requestTo("http://regulatory.test/api/v1/requirements/" + REQUIREMENT_ID + "/review"))
			.andRespond(withServerError());

		assertThatThrownBy(() -> client.reviewRequirement(REQUIREMENT_ID,
				new RegulatoryApiRequirementReviewRequestDto(UpstreamReviewStatus.REJECTED, "admin-console", null)))
			.isExactlyInstanceOf(RestClientException.class)
			.hasMessage("The regulatory API returned 500");
	}

	@Test
	void aClientErrorKeepsItsStatusAndBody() {
		String problem = "{\"status\":404,\"detail\":\"File " + FILE_ID + " not found\"}";
		server.expect(requestTo("http://regulatory.test/api/v1/files/" + FILE_ID))
			.andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem));

		assertThatThrownBy(() -> client.updateFile(FILE_ID, FILE_REQUEST))
			.isInstanceOfSatisfying(HttpClientErrorException.class, ex -> {
				assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
				assertThat(ex.getResponseBodyAsString()).isEqualTo(problem);
			});
	}

	@Test
	void aServerErrorIsThrownAsAnInvalidResponseOfTheRegulatoryApi() {
		server.expect(requestTo("http://regulatory.test/api/v1/files/" + FILE_ID)).andRespond(withServerError());

		assertThatThrownBy(() -> client.updateFile(FILE_ID, FILE_REQUEST)).isExactlyInstanceOf(RestClientException.class)
			.hasMessage("The regulatory API returned 500");
	}

	@Test
	void anUnreachableApiIsThrownAsUnavailable() {
		server.expect(requestTo("http://regulatory.test/api/v1/files/" + FILE_ID))
			.andRespond(withException(new ConnectException("Connection refused")));

		assertThatThrownBy(() -> client.updateFile(FILE_ID, FILE_REQUEST)).isExactlyInstanceOf(RestClientException.class)
			.hasMessage("The regulatory API is unavailable")
			.hasRootCauseInstanceOf(IOException.class);
	}

}
