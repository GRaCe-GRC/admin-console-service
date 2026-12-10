package io.github.gracegrc.adminconsoleservice.service.regulatory;

import io.github.gracegrc.adminconsoleservice.boot.client.RegulatoryApiClient;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementUpdateRequestDto;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RegulatoryApiServiceImpl implements RegulatoryApiService {

	private final RegulatoryApiClient regulatoryApiClient;

	public RegulatoryApiServiceImpl(RegulatoryApiClient regulatoryApiClient) {
		this.regulatoryApiClient = regulatoryApiClient;
	}

	@Override
	public void updateAuthority(UUID id, RegulatoryApiAuthorityUpdateRequestDto request) {
		regulatoryApiClient.updateAuthority(id, request);
	}

	@Override
	public void updateFramework(UUID id, RegulatoryApiFrameworkUpdateRequestDto request) {
		regulatoryApiClient.updateFramework(id, request);
	}

	@Override
	public void updateFile(UUID id, RegulatoryApiFileUpdateRequestDto request) {
		regulatoryApiClient.updateFile(id, request);
	}

	@Override
	public RegulatoryApiRequirementResponseDto findRequirementById(UUID id) {
		return regulatoryApiClient.findRequirementById(id);
	}

	@Override
	public void updateRequirement(UUID id, RegulatoryApiRequirementUpdateRequestDto request) {
		regulatoryApiClient.updateRequirement(id, request);
	}

	@Override
	public void reviewRequirement(UUID id, RegulatoryApiRequirementReviewRequestDto request) {
		regulatoryApiClient.reviewRequirement(id, request);
	}

}
