package io.github.gracegrc.adminconsoleservice.domain.model.dto;

import java.time.Instant;
import java.util.UUID;

public record DashboardMappedRequirement(
		UUID mappingId,
		UUID requirementId,
		String provisionRef,
		String heading,
		UUID fileId,
		String fileTitle,
		UUID frameworkId,
		String frameworkName,
		UUID authorityId,
		String authorityName,
		String rationale,
		ReviewStatus status,
		String reviewedBy,
		Instant reviewedAt,
		String reviewComment) {
}
