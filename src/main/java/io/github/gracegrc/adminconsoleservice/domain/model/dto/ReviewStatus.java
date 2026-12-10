package io.github.gracegrc.adminconsoleservice.domain.model.dto;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

public enum ReviewStatus {

	PENDING, APPROVED, REJECTED,

	@JsonEnumDefaultValue
	UNKNOWN

}
