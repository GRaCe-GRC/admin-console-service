package io.github.gracegrc.adminconsoleservice.domain.model.dto;

import java.time.Instant;
import java.util.UUID;

public record DashboardMappedControl(
		UUID mappingId,
		UUID controlId,
		String controlRef,
		String title,
		String rationale,
		ReviewStatus status,
		String reviewedBy,
		Instant reviewedAt,
		String reviewComment) {
}
