package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.mapper.ControlGroupMapper;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlGroupRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlGroupUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.control.ControlApiService;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ControlGroupServiceImpl implements ControlGroupService {

	private final ControlApiService controlApiService;

	public ControlGroupServiceImpl(ControlApiService controlApiService) {
		this.controlApiService = controlApiService;
	}

	@Override
	public UUID createControlGroup(ControlGroupRequestDto request) {
		return controlApiService.createControlGroup(ControlGroupMapper.toControlApiRequest(request));
	}

	@Override
	public void updateControlGroup(UUID id, ControlGroupUpdateRequestDto request) {
		controlApiService.updateControlGroup(id, ControlGroupMapper.toControlApiUpdateRequest(request));
	}

	@Override
	public void deleteControlGroup(UUID id) {
		controlApiService.deleteControlGroup(id);
	}

}
