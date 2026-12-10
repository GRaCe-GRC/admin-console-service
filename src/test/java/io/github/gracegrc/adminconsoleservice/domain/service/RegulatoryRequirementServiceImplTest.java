package io.github.gracegrc.adminconsoleservice.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewStatus;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

@ExtendWith(MockitoExtension.class)
class RegulatoryRequirementServiceImplTest {

	private static final UUID ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	private static final UUID PARENT_ID = UUID.fromString("8a1b2c3d-4e5f-4a6b-9c7d-0e1f2a3b4c5d");

	private static final RegulatoryRequirementRequestDto REQUEST = new RegulatoryRequirementRequestDto(
			PARENT_ID, null, "Art. 5(2)", "Governance", "Financial entities shall...");

	private static final RegulatoryIngestionRequirementRequestDto CALLED_SERVICE_REQUEST = new RegulatoryIngestionRequirementRequestDto(
			PARENT_ID, null, "Art. 5(2)", "Governance", "Financial entities shall...", "admin-console");

	private static final RegulatoryRequirementUpdateRequestDto UPDATE_REQUEST = new RegulatoryRequirementUpdateRequestDto(
			"Art. 5(2)", null, null);

	private static final RegulatoryApiRequirementUpdateRequestDto CALLED_SERVICE_UPDATE_REQUEST = new RegulatoryApiRequirementUpdateRequestDto(
			"Art. 5(2)", null, null);

	@Mock
	private RegulatoryIngestionService regulatoryIngestionService;

	@Mock
	private RegulatoryApiService regulatoryApiService;

	@InjectMocks
	private RegulatoryRequirementServiceImpl regulatoryRequirementService;

	@Test
	void createRequirementSendsItWithCreatedByAdminConsoleAndReturnsTheNewId() {
		given(regulatoryIngestionService.createRequirement(CALLED_SERVICE_REQUEST)).willReturn(ID);

		assertThat(regulatoryRequirementService.createRequirement(REQUEST)).isEqualTo(ID);
	}

	@Test
	void createRequirementThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		given(regulatoryIngestionService.createRequirement(CALLED_SERVICE_REQUEST)).willThrow(notFound);

		assertThatThrownBy(() -> regulatoryRequirementService.createRequirement(REQUEST)).isSameAs(notFound);
	}

	@Test
	void updateRequirementSendsEveryField() {
		regulatoryRequirementService.updateRequirement(ID, UPDATE_REQUEST);

		then(regulatoryApiService).should().updateRequirement(ID, CALLED_SERVICE_UPDATE_REQUEST);
	}

	@Test
	void reviewRequirementSendsTheReviewToTheRegulatoryApiWithReviewedByAdminConsole() {
		regulatoryRequirementService.reviewRequirement(ID, new ReviewRequestDto(ReviewStatus.REJECTED, "Not one"));

		then(regulatoryApiService).should()
			.reviewRequirement(ID, new RegulatoryApiRequirementReviewRequestDto(UpstreamReviewStatus.REJECTED,
					"admin-console", "Not one"));
		then(regulatoryIngestionService).shouldHaveNoInteractions();
	}

	private static HttpClientErrorException notFound() {
		return HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, new byte[0], null);
	}

}
