package io.github.gracegrc.adminconsoleservice.domain.model.exception;

import java.util.UUID;

public class RequirementHasMappingsException extends RuntimeException {

	public RequirementHasMappingsException(UUID id) {
		super("Requirement " + id + " has mappings. Remove them first.");
	}

}
