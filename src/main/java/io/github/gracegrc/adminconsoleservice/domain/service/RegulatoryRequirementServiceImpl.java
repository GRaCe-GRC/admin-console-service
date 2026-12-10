package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.mapper.RegulatoryRequirementMapper;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RegulatoryRequirementServiceImpl implements RegulatoryRequirementService {

	private final RegulatoryIngestionService regulatoryIngestionService;

	private final RegulatoryApiService regulatoryApiService;

	public RegulatoryRequirementServiceImpl(RegulatoryIngestionService regulatoryIngestionService,
			RegulatoryApiService regulatoryApiService) {
		this.regulatoryIngestionService = regulatoryIngestionService;
		this.regulatoryApiService = regulatoryApiService;
	}

	@Override
	public UUID createRequirement(RegulatoryRequirementRequestDto request) {
		return regulatoryIngestionService.createRequirement(RegulatoryRequirementMapper.toIngestionRequest(request));
	}

	@Override
	public void updateRequirement(UUID id, RegulatoryRequirementUpdateRequestDto request) {
		regulatoryApiService.updateRequirement(id, RegulatoryRequirementMapper.toRegulatoryApiUpdateRequest(request));
	}

	@Override
	public void reviewRequirement(UUID id, ReviewRequestDto request) {
		regulatoryApiService.reviewRequirement(id, RegulatoryRequirementMapper.toRegulatoryApiReviewRequest(request));
	}

}
