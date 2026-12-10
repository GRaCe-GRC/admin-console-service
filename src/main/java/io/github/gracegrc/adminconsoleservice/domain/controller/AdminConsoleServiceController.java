package io.github.gracegrc.adminconsoleservice.domain.controller;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlGroupRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlGroupUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.DashboardResponseDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.service.ControlGroupService;
import io.github.gracegrc.adminconsoleservice.domain.service.ControlService;
import io.github.gracegrc.adminconsoleservice.domain.service.DashboardService;
import io.github.gracegrc.adminconsoleservice.domain.service.MappingService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryAuthorityService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryFileService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryFrameworkService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryRequirementService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/dashboard")
public class AdminConsoleServiceController {

	private final DashboardService dashboardService;

	private final RegulatoryAuthorityService regulatoryAuthorityService;

	private final RegulatoryFrameworkService regulatoryFrameworkService;

	private final RegulatoryFileService regulatoryFileService;

	private final RegulatoryRequirementService regulatoryRequirementService;

	private final ControlGroupService controlGroupService;

	private final ControlService controlService;

	private final MappingService mappingService;

	public AdminConsoleServiceController(DashboardService dashboardService,
			RegulatoryAuthorityService regulatoryAuthorityService, RegulatoryFrameworkService regulatoryFrameworkService,
			RegulatoryFileService regulatoryFileService, RegulatoryRequirementService regulatoryRequirementService,
			ControlGroupService controlGroupService, ControlService controlService, MappingService mappingService) {
		this.dashboardService = dashboardService;
		this.regulatoryAuthorityService = regulatoryAuthorityService;
		this.regulatoryFrameworkService = regulatoryFrameworkService;
		this.regulatoryFileService = regulatoryFileService;
		this.regulatoryRequirementService = regulatoryRequirementService;
		this.controlGroupService = controlGroupService;
		this.controlService = controlService;
		this.mappingService = mappingService;
	}

	@GetMapping
	public DashboardResponseDto retrieveDashboard() {
		return dashboardService.retrieveDashboard();
	}

	@PostMapping("/authorities")
	public ResponseEntity<Void> create(@Valid @RequestBody RegulatoryAuthorityRequestDto request) {
		UUID id = regulatoryAuthorityService.createAuthority(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).build();
	}

	@PutMapping("/authorities/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateAuthority(@PathVariable UUID id,
			@Valid @RequestBody RegulatoryAuthorityUpdateRequestDto request) {
		regulatoryAuthorityService.updateAuthority(id, request);
	}

	@DeleteMapping("/authorities/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID id) {
		regulatoryAuthorityService.deleteAuthority(id);
	}

	@PostMapping("/frameworks")
	public ResponseEntity<Void> createFramework(@Valid @RequestBody RegulatoryFrameworkRequestDto request) {
		UUID id = regulatoryFrameworkService.createFramework(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).build();
	}

	@PutMapping("/frameworks/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateFramework(@PathVariable UUID id,
			@Valid @RequestBody RegulatoryFrameworkUpdateRequestDto request) {
		regulatoryFrameworkService.updateFramework(id, request);
	}

	@DeleteMapping("/frameworks/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteFramework(@PathVariable UUID id) {
		regulatoryFrameworkService.deleteFramework(id);
	}

	@PostMapping("/files")
	public ResponseEntity<Void> createFile(@Valid @RequestBody RegulatoryFileRequestDto request) {
		UUID id = regulatoryFileService.createFile(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).build();
	}

	@PutMapping("/files/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateFile(@PathVariable UUID id, @Valid @RequestBody RegulatoryFileUpdateRequestDto request) {
		regulatoryFileService.updateFile(id, request);
	}

	@DeleteMapping("/files/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteFile(@PathVariable UUID id) {
		regulatoryFileService.deleteFile(id);
	}

	@PostMapping(path = "/files/{id}/content", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void storeFileContent(@PathVariable UUID id, @Valid @ModelAttribute RegulatoryFileContentRequestDto request) {
		regulatoryFileService.storeFileContent(id, request);
	}

	@GetMapping("/files/{id}/content")
	public ResponseEntity<InputStreamResource> retrieveFileContent(@PathVariable UUID id) {
		RegulatoryFileContentResponseDto content = regulatoryFileService.findFileContent(id);
		return ResponseEntity.ok().headers(content.headers()).body(new InputStreamResource(content.content()));
	}

	@PostMapping("/requirements")
	public ResponseEntity<Void> createRequirement(@Valid @RequestBody RegulatoryRequirementRequestDto request) {
		UUID id = regulatoryRequirementService.createRequirement(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).build();
	}

	@PutMapping("/requirements/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateRequirement(@PathVariable UUID id,
			@Valid @RequestBody RegulatoryRequirementUpdateRequestDto request) {
		regulatoryRequirementService.updateRequirement(id, request);
	}

	@PutMapping("/requirements/{id}/review")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reviewRequirement(@PathVariable UUID id, @Valid @RequestBody ReviewRequestDto request) {
		regulatoryRequirementService.reviewRequirement(id, request);
	}

	@DeleteMapping("/requirements/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteRequirement(@PathVariable UUID id) {
		mappingService.deleteRequirement(id);
	}

	@PostMapping("/control-groups")
	public ResponseEntity<Void> createControlGroup(@Valid @RequestBody ControlGroupRequestDto request) {
		UUID id = controlGroupService.createControlGroup(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).build();
	}

	@PutMapping("/control-groups/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateControlGroup(@PathVariable UUID id, @Valid @RequestBody ControlGroupUpdateRequestDto request) {
		controlGroupService.updateControlGroup(id, request);
	}

	@DeleteMapping("/control-groups/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteControlGroup(@PathVariable UUID id) {
		controlGroupService.deleteControlGroup(id);
	}

	@PostMapping("/controls")
	public ResponseEntity<Void> createControl(@Valid @RequestBody ControlRequestDto request) {
		UUID id = controlService.createControl(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).build();
	}

	@PutMapping("/controls/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateControl(@PathVariable UUID id, @Valid @RequestBody ControlUpdateRequestDto request) {
		controlService.updateControl(id, request);
	}

	@PutMapping("/controls/{id}/review")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reviewControl(@PathVariable UUID id, @Valid @RequestBody ReviewRequestDto request) {
		controlService.reviewControl(id, request);
	}

	@DeleteMapping("/controls/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteControl(@PathVariable UUID id) {
		mappingService.deleteControl(id);
	}

	@PostMapping("/mappings")
	public ResponseEntity<Void> createMapping(@Valid @RequestBody ControlMappingRequestDto request) {
		UUID id = mappingService.createMapping(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).build();
	}

	@PutMapping("/mappings/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateMapping(@PathVariable UUID id, @Valid @RequestBody ControlMappingUpdateRequestDto request) {
		mappingService.updateMapping(id, request);
	}

	@PutMapping("/mappings/{id}/review")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reviewMapping(@PathVariable UUID id, @Valid @RequestBody ReviewRequestDto request) {
		mappingService.reviewMapping(id, request);
	}

	@DeleteMapping("/mappings/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteMapping(@PathVariable UUID id) {
		mappingService.deleteMapping(id);
	}

}
