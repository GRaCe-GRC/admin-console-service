package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.mapper.RegulatoryAuthorityMapper;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RegulatoryAuthorityServiceImpl implements RegulatoryAuthorityService {

	private final RegulatoryIngestionService regulatoryIngestionService;

	private final RegulatoryApiService regulatoryApiService;

	public RegulatoryAuthorityServiceImpl(RegulatoryIngestionService regulatoryIngestionService,
			RegulatoryApiService regulatoryApiService) {
		this.regulatoryIngestionService = regulatoryIngestionService;
		this.regulatoryApiService = regulatoryApiService;
	}

	@Override
	public UUID createAuthority(RegulatoryAuthorityRequestDto request) {
		return regulatoryIngestionService.createAuthority(RegulatoryAuthorityMapper.toIngestionRequest(request));
	}

	@Override
	public void updateAuthority(UUID id, RegulatoryAuthorityUpdateRequestDto request) {
		regulatoryApiService.updateAuthority(id, RegulatoryAuthorityMapper.toRegulatoryApiUpdateRequest(request));
	}

	@Override
	public void deleteAuthority(UUID id) {
		regulatoryIngestionService.deleteAuthority(id);
	}

}
