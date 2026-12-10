package io.github.gracegrc.adminconsoleservice.service.model.dto;

public record RegulatoryApiRequirementReviewRequestDto(UpstreamReviewStatus status, String reviewedBy, String comment) {
}
