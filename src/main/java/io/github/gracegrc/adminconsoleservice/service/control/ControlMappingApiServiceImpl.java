package io.github.gracegrc.adminconsoleservice.service.control;

import io.github.gracegrc.adminconsoleservice.boot.client.ControlMappingApiClient;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingUpdateRequestDto;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ControlMappingApiServiceImpl implements ControlMappingApiService {

	private final ControlMappingApiClient controlMappingApiClient;

	public ControlMappingApiServiceImpl(ControlMappingApiClient controlMappingApiClient) {
		this.controlMappingApiClient = controlMappingApiClient;
	}

	@Override
	public UUID createMapping(ControlMappingApiMappingRequestDto request) {
		return controlMappingApiClient.createMapping(request);
	}

	@Override
	public List<ControlMappingApiMappingResponseDto> findAllMappings() {
		return controlMappingApiClient.findAllMappings();
	}

	@Override
	public ControlMappingApiMappingResponseDto findMappingById(UUID id) {
		return controlMappingApiClient.findMappingById(id);
	}

	@Override
	public List<ControlMappingApiMappingResponseDto> findMappingsByRequirementId(UUID requirementId) {
		return controlMappingApiClient.findMappingsByRequirementId(requirementId);
	}

	@Override
	public List<ControlMappingApiMappingResponseDto> findMappingsByControlId(UUID controlId) {
		return controlMappingApiClient.findMappingsByControlId(controlId);
	}

	@Override
	public void updateMapping(UUID id, ControlMappingApiMappingUpdateRequestDto request) {
		controlMappingApiClient.updateMapping(id, request);
	}

	@Override
	public void reviewMapping(UUID id, ControlMappingApiMappingReviewRequestDto request) {
		controlMappingApiClient.reviewMapping(id, request);
	}

	@Override
	public void deleteMapping(UUID id) {
		controlMappingApiClient.deleteMapping(id);
	}

}
