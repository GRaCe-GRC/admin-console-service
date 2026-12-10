package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlGroupRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlGroupUpdateRequestDto;
import java.util.UUID;

public interface ControlGroupService {

	UUID createControlGroup(ControlGroupRequestDto request);

	void updateControlGroup(UUID id, ControlGroupUpdateRequestDto request);

	void deleteControlGroup(UUID id);

}
