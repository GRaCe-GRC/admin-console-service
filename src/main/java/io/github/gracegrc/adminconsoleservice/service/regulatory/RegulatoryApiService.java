package io.github.gracegrc.adminconsoleservice.service.regulatory;

import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementUpdateRequestDto;
import java.util.UUID;

public interface RegulatoryApiService {

	void updateAuthority(UUID id, RegulatoryApiAuthorityUpdateRequestDto request);

	void updateFramework(UUID id, RegulatoryApiFrameworkUpdateRequestDto request);

	void updateFile(UUID id, RegulatoryApiFileUpdateRequestDto request);

	RegulatoryApiRequirementResponseDto findRequirementById(UUID id);

	void updateRequirement(UUID id, RegulatoryApiRequirementUpdateRequestDto request);

	void reviewRequirement(UUID id, RegulatoryApiRequirementReviewRequestDto request);

}
