package io.github.gracegrc.adminconsoleservice.service.model.dto;

import java.util.UUID;

public record RegulatoryIngestionRequirementRequestDto(
		UUID fileId,
		UUID parentRequirementId,
		String provisionRef,
		String heading,
		String text,
		String createdBy) {
}
