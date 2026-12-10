package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import java.util.UUID;

public interface RegulatoryRequirementService {

	UUID createRequirement(RegulatoryRequirementRequestDto request);

	void updateRequirement(UUID id, RegulatoryRequirementUpdateRequestDto request);

	void reviewRequirement(UUID id, ReviewRequestDto request);

}
