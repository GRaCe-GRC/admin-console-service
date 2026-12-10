package io.github.gracegrc.adminconsoleservice.domain.mapper;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.IngestionStatus;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionStatus;

public final class RegulatoryFileMapper {

	private static final String CREATED_BY = "admin-console";

	private static final String STORED_BY = "admin-console";

	private RegulatoryFileMapper() {
	}

	public static RegulatoryIngestionFileRequestDto toIngestionRequest(RegulatoryFileRequestDto request) {
		return new RegulatoryIngestionFileRequestDto(request.frameworkId(), request.title(), request.sourceUrl(),
				request.versionLabel(), request.publicationDate(), CREATED_BY);
	}

	public static RegulatoryApiFileUpdateRequestDto toRegulatoryApiUpdateRequest(
			RegulatoryFileUpdateRequestDto request) {
		return new RegulatoryApiFileUpdateRequestDto(request.title(), request.sourceUrl(), request.versionLabel(),
				request.publicationDate());
	}

	public static RegulatoryIngestionFileContentRequestDto toIngestionContentRequest(
			RegulatoryFileContentRequestDto request) {
		return new RegulatoryIngestionFileContentRequestDto(request.file(), STORED_BY);
	}

	public static RegulatoryFileContentResponseDto toContentResponseDto(
			RegulatoryIngestionFileContentResponseDto content) {
		return new RegulatoryFileContentResponseDto(content.content(), content.headers());
	}

	public static IngestionStatus toIngestionStatus(RegulatoryIngestionStatus status) {
		return status != null ? IngestionStatus.valueOf(status.name()) : null;
	}

}
