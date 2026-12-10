package io.github.gracegrc.adminconsoleservice.domain.model.exception;

import java.util.UUID;

public class MappingNeedsApprovedContentException extends RuntimeException {

	public MappingNeedsApprovedContentException(UUID id) {
		super("Mapping " + id + " needs an approved requirement and control. Approve them first.");
	}

}
