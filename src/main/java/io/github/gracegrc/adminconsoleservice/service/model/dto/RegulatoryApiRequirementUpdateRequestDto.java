package io.github.gracegrc.adminconsoleservice.service.model.dto;

public record RegulatoryApiRequirementUpdateRequestDto(
		String provisionRef,
		String heading,
		String text) {
}
