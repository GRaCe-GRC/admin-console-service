package io.github.gracegrc.adminconsoleservice.domain.model.dto;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

public enum IngestionStatus {

	AWAITING_CONTENT, STORED, INGESTED,

	@JsonEnumDefaultValue
	UNKNOWN

}
