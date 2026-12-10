package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import java.util.UUID;

public interface MappingService {

	UUID createMapping(ControlMappingRequestDto request);

	void updateMapping(UUID id, ControlMappingUpdateRequestDto request);

	void reviewMapping(UUID id, ReviewRequestDto request);

	void deleteMapping(UUID id);

	void deleteRequirement(UUID id);

	void deleteControl(UUID id);

}
