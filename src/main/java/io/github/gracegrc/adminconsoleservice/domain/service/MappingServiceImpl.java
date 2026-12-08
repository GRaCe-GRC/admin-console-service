package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.service.control.ControlApiService;
import io.github.gracegrc.adminconsoleservice.service.control.ControlMappingApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.springframework.stereotype.Service;

@Service
public class MappingServiceImpl implements MappingService {

	private final RegulatoryApiService regulatoryApiService;

	private final ControlApiService controlApiService;

	private final ControlMappingApiService controlMappingApiService;

	private final Executor dashboardExecutor;

	public MappingServiceImpl(RegulatoryApiService regulatoryApiService, ControlApiService controlApiService,
			ControlMappingApiService controlMappingApiService, Executor dashboardExecutor) {
		this.regulatoryApiService = regulatoryApiService;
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
		return controlMappingApiService.createMapping(request);
	}

}
