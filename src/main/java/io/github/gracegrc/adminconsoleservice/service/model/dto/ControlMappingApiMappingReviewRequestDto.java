package io.github.gracegrc.adminconsoleservice.service.model.dto;

public record ControlMappingApiMappingReviewRequestDto(UpstreamReviewStatus status, String reviewedBy, String comment) {
}
