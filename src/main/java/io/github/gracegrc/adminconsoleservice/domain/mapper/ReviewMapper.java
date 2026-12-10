package io.github.gracegrc.adminconsoleservice.domain.mapper;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewStatus;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;

public final class ReviewMapper {

	private ReviewMapper() {
	}

	public static ReviewStatus toReviewStatus(UpstreamReviewStatus status) {
		return status != null ? ReviewStatus.valueOf(status.name()) : null;
	}

	public static UpstreamReviewStatus toUpstreamReviewStatus(ReviewStatus status) {
		return status != null ? UpstreamReviewStatus.valueOf(status.name()) : null;
	}

}
