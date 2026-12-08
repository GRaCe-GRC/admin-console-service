package io.github.gracegrc.adminconsoleservice.domain.model.exception;

import java.util.UUID;

public class ControlHasMappingsException extends RuntimeException {

	public ControlHasMappingsException(UUID id) {
		super("Control " + id + " has mappings. Remove them first.");
	}

}
