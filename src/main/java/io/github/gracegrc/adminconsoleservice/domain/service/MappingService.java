package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingRequestDto;
import java.util.UUID;

public interface MappingService {

	UUID createMapping(ControlMappingRequestDto request);

}
