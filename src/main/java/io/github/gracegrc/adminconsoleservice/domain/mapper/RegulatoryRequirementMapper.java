package io.github.gracegrc.adminconsoleservice.domain.mapper;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionRequirementRequestDto;

public final class RegulatoryRequirementMapper {

	private static final String CREATED_BY = "admin-console";

	private static final String REVIEWED_BY = "admin-console";

	private RegulatoryRequirementMapper() {
	}

	public static RegulatoryIngestionRequirementRequestDto toIngestionRequest(RegulatoryRequirementRequestDto request) {
		return new RegulatoryIngestionRequirementRequestDto(request.fileId(), request.parentRequirementId(),
				request.provisionRef(), request.heading(), request.text(), CREATED_BY);
	}

	public static RegulatoryApiRequirementUpdateRequestDto toRegulatoryApiUpdateRequest(
			RegulatoryRequirementUpdateRequestDto request) {
		return new RegulatoryApiRequirementUpdateRequestDto(request.provisionRef(), request.heading(), request.text());
	}

	public static RegulatoryApiRequirementReviewRequestDto toRegulatoryApiReviewRequest(ReviewRequestDto request) {
		return new RegulatoryApiRequirementReviewRequestDto(ReviewMapper.toUpstreamReviewStatus(request.status()),
				REVIEWED_BY, request.comment());
	}

}
