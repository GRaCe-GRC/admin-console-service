package io.github.gracegrc.adminconsoleservice.domain.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewStatus;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.MappingNeedsApprovedContentException;
import io.github.gracegrc.adminconsoleservice.domain.service.ControlGroupService;
import io.github.gracegrc.adminconsoleservice.domain.service.ControlService;
import io.github.gracegrc.adminconsoleservice.domain.service.DashboardService;
import io.github.gracegrc.adminconsoleservice.domain.service.MappingService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryAuthorityService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryFileService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryFrameworkService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryRequirementService;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@WebMvcTest(AdminConsoleServiceController.class)
class AdminConsoleServiceControllerReviewTest {

	private static final UUID REQUIREMENT_ID = UUID.fromString("5d6e7f80-1a2b-4c3d-8e4f-5a6b7c8d9e0f");

	private static final UUID CONTROL_ID = UUID.fromString("80910213-4d5e-4f60-b172-8d9e0f1a2b3c");

	private static final UUID MAPPING_ID = UUID.fromString("7f809102-3c4d-4e5f-a061-7c8d9e0f1a2b");

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private DashboardService dashboardService;

	@MockitoBean
	private RegulatoryAuthorityService regulatoryAuthorityService;

	@MockitoBean
	private RegulatoryFrameworkService regulatoryFrameworkService;

	@MockitoBean
	private RegulatoryFileService regulatoryFileService;

	@MockitoBean
	private RegulatoryRequirementService regulatoryRequirementService;

	@MockitoBean
	private ControlGroupService controlGroupService;

	@MockitoBean
	private ControlService controlService;

	@MockitoBean
	private MappingService mappingService;

	@Test
	void putRequirementReviewPassesItOnAndReturnsNoContent() {
		assertThat(review("requirements", REQUIREMENT_ID, "{\"status\":\"APPROVED\",\"comment\":\"Checked\"}"))
			.hasStatus(HttpStatus.NO_CONTENT)
			.body()
			.isEmpty();

		then(regulatoryRequirementService).should()
			.reviewRequirement(REQUIREMENT_ID, new ReviewRequestDto(ReviewStatus.APPROVED, "Checked"));
	}

	@Test
	void putControlReviewPassesItOnAndReturnsNoContent() {
		assertThat(review("controls", CONTROL_ID, "{\"status\":\"REJECTED\"}")).hasStatus(HttpStatus.NO_CONTENT)
			.body()
			.isEmpty();

		then(controlService).should().reviewControl(CONTROL_ID, new ReviewRequestDto(ReviewStatus.REJECTED, null));
	}

	@Test
	void putMappingReviewPassesItOnAndReturnsNoContent() {
		assertThat(review("mappings", MAPPING_ID, "{\"status\":\"PENDING\",\"comment\":\"Reopened\"}"))
			.hasStatus(HttpStatus.NO_CONTENT)
			.body()
			.isEmpty();

		then(mappingService).should().reviewMapping(MAPPING_ID, new ReviewRequestDto(ReviewStatus.PENDING, "Reopened"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "requirements", "controls", "mappings" })
	void putReviewWithoutAStatusOrWithATooLongCommentReturnsBadRequest(String resource) {
		assertThat(review(resource, UUID.randomUUID(), "{\"comment\":\"" + "x".repeat(2001) + "\"}"))
			.hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.isLenientlyEqualTo("{\"status\":400,\"errors\":{\"status\":\"must not be null\","
					+ "\"comment\":\"size must be between 0 and 2000\"}}");
		thenNoServiceWasCalled();
	}

	@ParameterizedTest
	@ValueSource(strings = { "requirements", "controls", "mappings" })
	void putReviewWithAnUnknownStatusReturnsBadRequestWithTheKnownStatuses(String resource) {
		assertThat(review(resource, UUID.randomUUID(), "{\"status\":\"ESCALATED\"}")).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.isLenientlyEqualTo(
					"{\"status\":400,\"errors\":{\"status\":\"must be one of PENDING, APPROVED, REJECTED\"}}");
		thenNoServiceWasCalled();
	}

	@Test
	void putReviewWithAMalformedBodyReturnsBadRequestWithoutErrors() {
		assertThat(review("controls", CONTROL_ID, "{\"status\":")).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.doesNotHavePath("$.errors");
		thenNoServiceWasCalled();
	}

	@Test
	void putReviewWithANonTextStatusReturnsBadRequestWithoutErrors() {
		assertThat(review("controls", CONTROL_ID, "{\"status\":[\"APPROVED\"]}")).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.doesNotHavePath("$.errors");
		thenNoServiceWasCalled();
	}

	@Test
	void putReviewWithAMalformedIdReturnsBadRequest() {
		assertThat(review("requirements", "not-a-uuid", "{\"status\":\"APPROVED\"}")).hasStatus(HttpStatus.BAD_REQUEST);
		thenNoServiceWasCalled();
	}

	@Test
	void putMappingApprovalWithoutApprovedContentReturnsConflict() {
		willThrow(new MappingNeedsApprovedContentException(MAPPING_ID)).given(mappingService)
			.reviewMapping(MAPPING_ID, new ReviewRequestDto(ReviewStatus.APPROVED, null));

		assertThat(review("mappings", MAPPING_ID, "{\"status\":\"APPROVED\"}")).hasStatus(HttpStatus.CONFLICT)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyJson()
			.isLenientlyEqualTo("{\"title\":\"Conflict\",\"status\":409,\"detail\":\"Mapping " + MAPPING_ID
					+ " needs an approved requirement and control. Approve them first.\"}");
	}

	@Test
	void putReviewWithTheCurrentStatusReturnsTheConflictUnchanged() {
		String problem = "{\"title\":\"Conflict\",\"status\":409,\"detail\":\"Control " + CONTROL_ID
				+ " is already APPROVED.\"}";
		willThrow(clientError(HttpStatus.CONFLICT, "Conflict", problem)).given(controlService)
			.reviewControl(any(), any());

		assertThat(review("controls", CONTROL_ID, "{\"status\":\"APPROVED\"}")).hasStatus(HttpStatus.CONFLICT)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyText()
			.isEqualTo(problem);
	}

	@Test
	void putReviewOfAnUnknownRequirementReturnsTheNotFoundUnchanged() {
		String problem = "{\"title\":\"Not Found\",\"status\":404,\"detail\":\"Requirement " + REQUIREMENT_ID
				+ " not found\"}";
		willThrow(clientError(HttpStatus.NOT_FOUND, "Not Found", problem)).given(regulatoryRequirementService)
			.reviewRequirement(any(), any());

		assertThat(review("requirements", REQUIREMENT_ID, "{\"status\":\"REJECTED\"}")).hasStatus(HttpStatus.NOT_FOUND)
			.bodyText()
			.isEqualTo(problem);
	}

	@Test
	void putReviewWhenTheCalledApiFailsReturnsBadGateway() {
		willThrow(new RestClientException("The control mapping API returned 500")).given(mappingService)
			.reviewMapping(any(), any());

		assertThat(review("mappings", MAPPING_ID, "{\"status\":\"REJECTED\"}")).hasStatus(HttpStatus.BAD_GATEWAY)
			.bodyJson()
			.isLenientlyEqualTo("{\"status\":502,\"detail\":\"The control mapping API returned 500\"}");
	}

	private MockMvcTester.MockMvcRequestBuilder review(String resource, Object id, String body) {
		return mvc.put()
			.uri("/api/dashboard/" + resource + "/{id}/review", id)
			.contentType(MediaType.APPLICATION_JSON)
			.content(body);
	}

	private void thenNoServiceWasCalled() {
		then(regulatoryRequirementService).shouldHaveNoInteractions();
		then(controlService).shouldHaveNoInteractions();
		then(mappingService).shouldHaveNoInteractions();
	}

	private static HttpClientErrorException clientError(HttpStatus status, String statusText, String problem) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
		return HttpClientErrorException.create(status, statusText, headers, problem.getBytes(StandardCharsets.UTF_8),
				StandardCharsets.UTF_8);
	}

}
