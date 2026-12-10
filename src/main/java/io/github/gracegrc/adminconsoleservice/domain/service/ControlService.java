package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import java.util.UUID;

public interface ControlService {

	UUID createControl(ControlRequestDto request);

	void updateControl(UUID id, ControlUpdateRequestDto request);

	void reviewControl(UUID id, ReviewRequestDto request);

}
