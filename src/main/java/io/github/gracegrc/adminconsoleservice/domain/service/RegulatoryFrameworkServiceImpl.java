package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.mapper.RegulatoryFrameworkMapper;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RegulatoryFrameworkServiceImpl implements RegulatoryFrameworkService {

	private final RegulatoryIngestionService regulatoryIngestionService;

	private final RegulatoryApiService regulatoryApiService;

	public RegulatoryFrameworkServiceImpl(RegulatoryIngestionService regulatoryIngestionService,
			RegulatoryApiService regulatoryApiService) {
		this.regulatoryIngestionService = regulatoryIngestionService;
		this.regulatoryApiService = regulatoryApiService;
	}

	@Override
	public UUID createFramework(RegulatoryFrameworkRequestDto request) {
		return regulatoryIngestionService.createFramework(RegulatoryFrameworkMapper.toIngestionRequest(request));
	}

	@Override
	public void updateFramework(UUID id, RegulatoryFrameworkUpdateRequestDto request) {
		regulatoryApiService.updateFramework(id, RegulatoryFrameworkMapper.toRegulatoryApiUpdateRequest(request));
	}

	@Override
	public void deleteFramework(UUID id) {
		regulatoryIngestionService.deleteFramework(id);
	}

}
