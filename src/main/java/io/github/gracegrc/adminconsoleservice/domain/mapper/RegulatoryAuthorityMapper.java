package io.github.gracegrc.adminconsoleservice.domain.mapper;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionAuthorityRequestDto;

public final class RegulatoryAuthorityMapper {

	private static final String CREATED_BY = "admin-console";

	private RegulatoryAuthorityMapper() {
	}

	public static RegulatoryIngestionAuthorityRequestDto toIngestionRequest(RegulatoryAuthorityRequestDto request) {
		return new RegulatoryIngestionAuthorityRequestDto(request.name(), request.jurisdiction(), CREATED_BY);
	}

	public static RegulatoryApiAuthorityUpdateRequestDto toRegulatoryApiUpdateRequest(
			RegulatoryAuthorityUpdateRequestDto request) {
		return new RegulatoryApiAuthorityUpdateRequestDto(request.name(), request.jurisdiction(), request.enabled());
	}

}
