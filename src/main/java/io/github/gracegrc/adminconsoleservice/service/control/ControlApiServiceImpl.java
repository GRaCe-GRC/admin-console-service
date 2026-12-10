package io.github.gracegrc.adminconsoleservice.service.control;

import io.github.gracegrc.adminconsoleservice.boot.client.ControlApiClient;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlGroupRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlGroupResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlGroupUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlUpdateRequestDto;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ControlApiServiceImpl implements ControlApiService {

	private final ControlApiClient controlApiClient;

	public ControlApiServiceImpl(ControlApiClient controlApiClient) {
		this.controlApiClient = controlApiClient;
	}

	@Override
	public List<ControlApiControlGroupResponseDto> findAllControlGroups() {
		return controlApiClient.findAllControlGroups();
	}

	@Override
	public List<ControlApiControlResponseDto> findAllControls() {
		return controlApiClient.findAllControls();
	}

	@Override
	public ControlApiControlResponseDto findControlById(UUID id) {
		return controlApiClient.findControlById(id);
	}

	@Override
	public UUID createControlGroup(ControlApiControlGroupRequestDto request) {
		return controlApiClient.createControlGroup(request);
	}

	@Override
	public void updateControlGroup(UUID id, ControlApiControlGroupUpdateRequestDto request) {
		controlApiClient.updateControlGroup(id, request);
	}

	@Override
	public void deleteControlGroup(UUID id) {
		controlApiClient.deleteControlGroup(id);
	}

	@Override
	public UUID createControl(ControlApiControlRequestDto request) {
		return controlApiClient.createControl(request);
	}

	@Override
	public void updateControl(UUID id, ControlApiControlUpdateRequestDto request) {
		controlApiClient.updateControl(id, request);
	}

	@Override
	public void deleteControl(UUID id) {
		controlApiClient.deleteControl(id);
	}

	@Override
	public void reviewControl(UUID id, ControlApiControlReviewRequestDto request) {
		controlApiClient.reviewControl(id, request);
	}

}
