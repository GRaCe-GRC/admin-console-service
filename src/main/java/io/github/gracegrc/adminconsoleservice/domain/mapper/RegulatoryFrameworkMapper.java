package io.github.gracegrc.adminconsoleservice.domain.mapper;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFrameworkRequestDto;

public final class RegulatoryFrameworkMapper {

	private static final String CREATED_BY = "admin-console";

	private RegulatoryFrameworkMapper() {
	}

	public static RegulatoryIngestionFrameworkRequestDto toIngestionRequest(RegulatoryFrameworkRequestDto request) {
		return new RegulatoryIngestionFrameworkRequestDto(request.authorityId(), request.name(), request.shortName(),
				request.citation(), CREATED_BY);
	}

	public static RegulatoryApiFrameworkUpdateRequestDto toRegulatoryApiUpdateRequest(
			RegulatoryFrameworkUpdateRequestDto request) {
		return new RegulatoryApiFrameworkUpdateRequestDto(request.name(), request.shortName(), request.citation(),
				request.enabled());
	}

}
