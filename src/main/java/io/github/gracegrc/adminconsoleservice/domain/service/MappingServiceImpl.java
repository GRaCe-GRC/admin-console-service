package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.mapper.ControlMappingMapper;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewStatus;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.ControlHasMappingsException;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.MappingNeedsApprovedContentException;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.RequirementHasMappingsException;
import io.github.gracegrc.adminconsoleservice.service.control.ControlApiService;
import io.github.gracegrc.adminconsoleservice.service.control.ControlMappingApiService;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.springframework.stereotype.Service;

@Service
public class MappingServiceImpl implements MappingService {

	private final RegulatoryApiService regulatoryApiService;

	private final RegulatoryIngestionService regulatoryIngestionService;

	private final ControlApiService controlApiService;

	private final ControlMappingApiService controlMappingApiService;

	private final Executor dashboardExecutor;

	public MappingServiceImpl(RegulatoryApiService regulatoryApiService,
			RegulatoryIngestionService regulatoryIngestionService, ControlApiService controlApiService,
			ControlMappingApiService controlMappingApiService, Executor dashboardExecutor) {
		this.regulatoryApiService = regulatoryApiService;
		this.regulatoryIngestionService = regulatoryIngestionService;
		this.controlApiService = controlApiService;
		this.controlMappingApiService = controlMappingApiService;
		this.dashboardExecutor = dashboardExecutor;
	}

	@Override
	public UUID createMapping(ControlMappingRequestDto request) {
		CompletableFuture<?> requirement = CompletableFuture
			.runAsync(() -> regulatoryApiService.findRequirementById(request.requirementId()), dashboardExecutor);
		CompletableFuture<?> control = CompletableFuture
			.runAsync(() -> controlApiService.findControlById(request.controlId()), dashboardExecutor);
		requirement.join();
		control.join();
		return controlMappingApiService.createMapping(ControlMappingMapper.toControlMappingApiRequest(request));
	}

	@Override
	public void updateMapping(UUID id, ControlMappingUpdateRequestDto request) {
		controlMappingApiService.updateMapping(id, ControlMappingMapper.toControlMappingApiUpdateRequest(request));
	}

	@Override
	public void reviewMapping(UUID id, ReviewRequestDto request) {
		if (request.status() == ReviewStatus.APPROVED) {
			ControlMappingApiMappingResponseDto mapping = controlMappingApiService.findMappingById(id);
			CompletableFuture<UpstreamReviewStatus> requirement = CompletableFuture.supplyAsync(
					() -> regulatoryApiService.findRequirementById(mapping.requirementId()).status(),
					dashboardExecutor);
			CompletableFuture<UpstreamReviewStatus> control = CompletableFuture
				.supplyAsync(() -> controlApiService.findControlById(mapping.controlId()).status(), dashboardExecutor);
			UpstreamReviewStatus requirementStatus = requirement.join();
			UpstreamReviewStatus controlStatus = control.join();
			if (requirementStatus != UpstreamReviewStatus.APPROVED || controlStatus != UpstreamReviewStatus.APPROVED) {
				throw new MappingNeedsApprovedContentException(id);
			}
		}
		controlMappingApiService.reviewMapping(id, ControlMappingMapper.toControlMappingApiReviewRequest(request));
	}

	@Override
	public void deleteMapping(UUID id) {
		controlMappingApiService.deleteMapping(id);
	}

	@Override
	public void deleteRequirement(UUID id) {
		if (!controlMappingApiService.findMappingsByRequirementId(id).isEmpty()) {
			throw new RequirementHasMappingsException(id);
		}
		regulatoryIngestionService.deleteRequirement(id);
	}

	@Override
	public void deleteControl(UUID id) {
		if (!controlMappingApiService.findMappingsByControlId(id).isEmpty()) {
			throw new ControlHasMappingsException(id);
		}
		controlApiService.deleteControl(id);
	}

}
