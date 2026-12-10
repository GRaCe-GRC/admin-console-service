package io.github.gracegrc.adminconsoleservice.domain.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewStatus;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RegulatoryRequirementMapperTest {

	private static final UUID FILE_ID = UUID.fromString("9b2c3d4e-5f60-4b7c-8d9e-1f2a3b4c5d6e");

	private static final UUID PARENT_ID = UUID.fromString("6e7f8091-2b3c-4d4e-9f50-6b7c8d9e0f1a");

	@Test
	void toIngestionRequestCopiesTheFieldsAndAddsCreatedBy() {
		RegulatoryIngestionRequirementRequestDto request = RegulatoryRequirementMapper.toIngestionRequest(
				new RegulatoryRequirementRequestDto(FILE_ID, PARENT_ID, "Art. 5(2)", "Governance",
						"Financial entities shall..."));

		assertThat(request).isEqualTo(new RegulatoryIngestionRequirementRequestDto(FILE_ID, PARENT_ID, "Art. 5(2)",
				"Governance", "Financial entities shall...", "admin-console"));
	}

	@Test
	void toIngestionRequestKeepsAMissingParent() {
		RegulatoryIngestionRequirementRequestDto request = RegulatoryRequirementMapper
			.toIngestionRequest(new RegulatoryRequirementRequestDto(FILE_ID, null, "Art. 5", null, null));

		assertThat(request).isEqualTo(
				new RegulatoryIngestionRequirementRequestDto(FILE_ID, null, "Art. 5", null, null, "admin-console"));
	}

	@Test
	void toRegulatoryApiUpdateRequestCopiesEveryField() {
		RegulatoryApiRequirementUpdateRequestDto request = RegulatoryRequirementMapper.toRegulatoryApiUpdateRequest(
				new RegulatoryRequirementUpdateRequestDto("Art. 5(2)", "Governance", "Financial entities shall..."));

		assertThat(request).isEqualTo(
				new RegulatoryApiRequirementUpdateRequestDto("Art. 5(2)", "Governance", "Financial entities shall..."));
	}

	@Test
	void toRegulatoryApiReviewRequestCopiesTheReviewAndAddsReviewedBy() {
		assertThat(RegulatoryRequirementMapper
			.toRegulatoryApiReviewRequest(new ReviewRequestDto(ReviewStatus.PENDING, "Reopened")))
			.isEqualTo(new RegulatoryApiRequirementReviewRequestDto(UpstreamReviewStatus.PENDING, "admin-console",
					"Reopened"));
	}

}
