package io.github.gracegrc.adminconsoleservice.service.control;

import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlGroupRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlGroupResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlGroupUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlUpdateRequestDto;
import java.util.List;
import java.util.UUID;

public interface ControlApiService {

	List<ControlApiControlGroupResponseDto> findAllControlGroups();

	List<ControlApiControlResponseDto> findAllControls();

	ControlApiControlResponseDto findControlById(UUID id);

	UUID createControlGroup(ControlApiControlGroupRequestDto request);

	void updateControlGroup(UUID id, ControlApiControlGroupUpdateRequestDto request);

	void deleteControlGroup(UUID id);

	UUID createControl(ControlApiControlRequestDto request);

	void updateControl(UUID id, ControlApiControlUpdateRequestDto request);

	void deleteControl(UUID id);

	void reviewControl(UUID id, ControlApiControlReviewRequestDto request);

}
