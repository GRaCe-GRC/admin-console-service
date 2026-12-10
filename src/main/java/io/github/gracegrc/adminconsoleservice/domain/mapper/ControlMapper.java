package io.github.gracegrc.adminconsoleservice.domain.mapper;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlUpdateRequestDto;

public final class ControlMapper {

	private static final String CREATED_BY = "admin-console";

	private static final String REVIEWED_BY = "admin-console";

	private ControlMapper() {
	}

	public static ControlApiControlRequestDto toControlApiRequest(ControlRequestDto request) {
		return new ControlApiControlRequestDto(request.groupId(), request.parentControlId(), request.controlRef(),
				request.title(), request.statement(), CREATED_BY);
	}

	public static ControlApiControlUpdateRequestDto toControlApiUpdateRequest(ControlUpdateRequestDto request) {
		return new ControlApiControlUpdateRequestDto(request.groupId(), request.parentControlId(),
				request.controlRef(), request.title(), request.statement());
	}

	public static ControlApiControlReviewRequestDto toControlApiReviewRequest(ReviewRequestDto request) {
		return new ControlApiControlReviewRequestDto(ReviewMapper.toUpstreamReviewStatus(request.status()), REVIEWED_BY,
				request.comment());
	}

}
