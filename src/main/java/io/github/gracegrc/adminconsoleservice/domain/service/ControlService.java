package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlUpdateRequestDto;
import java.util.UUID;

public interface ControlService {

	UUID createControl(ControlRequestDto request);

	void updateControl(UUID id, ControlUpdateRequestDto request);

}
