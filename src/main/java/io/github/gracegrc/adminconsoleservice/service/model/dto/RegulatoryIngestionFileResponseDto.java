package io.github.gracegrc.adminconsoleservice.service.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.IngestionStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record RegulatoryIngestionFileResponseDto(
		UUID id,
		UUID frameworkId,
		String title,
		String sourceUrl,
		String versionLabel,
		LocalDate publicationDate,
		@JsonFormat(with = JsonFormat.Feature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)
		IngestionStatus ingestionStatus,
		String contentType,
		Long sizeBytes,
		String originalFileName,
		Instant storedAt,
		Instant createdAt,
		String createdBy) {
}
