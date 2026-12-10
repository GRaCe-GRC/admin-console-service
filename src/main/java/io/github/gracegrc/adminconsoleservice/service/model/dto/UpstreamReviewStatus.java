package io.github.gracegrc.adminconsoleservice.service.model.dto;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

public enum UpstreamReviewStatus {

	PENDING, APPROVED, REJECTED,

	@JsonEnumDefaultValue
	UNKNOWN

}
