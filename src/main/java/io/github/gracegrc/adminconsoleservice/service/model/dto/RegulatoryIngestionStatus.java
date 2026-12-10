package io.github.gracegrc.adminconsoleservice.service.model.dto;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

public enum RegulatoryIngestionStatus {

	AWAITING_CONTENT, STORED, INGESTED,

	@JsonEnumDefaultValue
	UNKNOWN

}
