package io.github.gracegrc.adminconsoleservice.service.model.dto;

public record ControlApiControlReviewRequestDto(UpstreamReviewStatus status, String reviewedBy, String comment) {
}
