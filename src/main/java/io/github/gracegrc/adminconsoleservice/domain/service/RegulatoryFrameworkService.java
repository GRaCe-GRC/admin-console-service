package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkUpdateRequestDto;
import java.util.UUID;

public interface RegulatoryFrameworkService {

	UUID createFramework(RegulatoryFrameworkRequestDto request);

	void updateFramework(UUID id, RegulatoryFrameworkUpdateRequestDto request);

	void deleteFramework(UUID id);

}
