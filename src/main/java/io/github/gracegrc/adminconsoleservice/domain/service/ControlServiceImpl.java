package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.mapper.ControlMapper;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.control.ControlApiService;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ControlServiceImpl implements ControlService {

	private final ControlApiService controlApiService;

	public ControlServiceImpl(ControlApiService controlApiService) {
		this.controlApiService = controlApiService;
	}

	@Override
	public UUID createControl(ControlRequestDto request) {
		return controlApiService.createControl(ControlMapper.toControlApiRequest(request));
	}

	@Override
	public void updateControl(UUID id, ControlUpdateRequestDto request) {
		controlApiService.updateControl(id, ControlMapper.toControlApiUpdateRequest(request));
	}

	@Override
	public void reviewControl(UUID id, ReviewRequestDto request) {
		controlApiService.reviewControl(id, ControlMapper.toControlApiReviewRequest(request));
	}

}
