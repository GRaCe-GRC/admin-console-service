package io.github.gracegrc.adminconsoleservice.domain.mapper;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionRequirementRequestDto;

public final class RegulatoryRequirementMapper {

	private RegulatoryRequirementMapper() {
	}

	public static RegulatoryIngestionRequirementRequestDto toIngestionRequest(RegulatoryRequirementRequestDto request,
			String createdBy) {
		return new RegulatoryIngestionRequirementRequestDto(request.fileId(), request.parentRequirementId(),
				request.provisionRef(), request.heading(), request.text(), createdBy);
	}

	public static RegulatoryApiRequirementUpdateRequestDto toRegulatoryApiUpdateRequest(
			RegulatoryRequirementUpdateRequestDto request) {
		return new RegulatoryApiRequirementUpdateRequestDto(request.provisionRef(), request.heading(), request.text());
	}

}
