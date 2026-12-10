package io.github.gracegrc.adminconsoleservice.service.control;

import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingUpdateRequestDto;
import java.util.List;
import java.util.UUID;

public interface ControlMappingApiService {

	UUID createMapping(ControlMappingApiMappingRequestDto request);

	List<ControlMappingApiMappingResponseDto> findAllMappings();

	ControlMappingApiMappingResponseDto findMappingById(UUID id);

	List<ControlMappingApiMappingResponseDto> findMappingsByRequirementId(UUID requirementId);

	List<ControlMappingApiMappingResponseDto> findMappingsByControlId(UUID controlId);

	void updateMapping(UUID id, ControlMappingApiMappingUpdateRequestDto request);

	void reviewMapping(UUID id, ControlMappingApiMappingReviewRequestDto request);

	void deleteMapping(UUID id);

}
