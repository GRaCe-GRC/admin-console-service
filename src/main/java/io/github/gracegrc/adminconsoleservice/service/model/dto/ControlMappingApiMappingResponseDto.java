package io.github.gracegrc.adminconsoleservice.service.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;
import java.util.UUID;

public record ControlMappingApiMappingResponseDto(
		UUID id,
		UUID requirementId,
		UUID controlId,
		String rationale,
		Instant createdAt,
		String createdBy,
		@JsonFormat(with = JsonFormat.Feature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)
		UpstreamReviewStatus status,
		String reviewedBy,
		Instant reviewedAt,
		String reviewComment) {
}
