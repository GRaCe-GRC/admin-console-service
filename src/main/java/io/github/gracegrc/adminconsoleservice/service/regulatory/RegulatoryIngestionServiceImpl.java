package io.github.gracegrc.adminconsoleservice.service.regulatory;

import io.github.gracegrc.adminconsoleservice.boot.client.RegulatoryIngestionServiceClient;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionAuthorityResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFrameworkRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFrameworkResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionRequirementResponseDto;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RegulatoryIngestionServiceImpl implements RegulatoryIngestionService {

	private final RegulatoryIngestionServiceClient regulatoryIngestionServiceClient;

	public RegulatoryIngestionServiceImpl(RegulatoryIngestionServiceClient regulatoryIngestionServiceClient) {
		this.regulatoryIngestionServiceClient = regulatoryIngestionServiceClient;
	}

	@Override
	public UUID createAuthority(RegulatoryIngestionAuthorityRequestDto request) {
		return regulatoryIngestionServiceClient.createAuthority(request);
	}

	@Override
	public List<RegulatoryIngestionAuthorityResponseDto> findAllAuthorities() {
		return regulatoryIngestionServiceClient.findAllAuthorities();
	}

	@Override
	public void deleteAuthority(UUID id) {
		regulatoryIngestionServiceClient.deleteAuthority(id);
	}

	@Override
	public UUID createFramework(RegulatoryIngestionFrameworkRequestDto request) {
		return regulatoryIngestionServiceClient.createFramework(request);
	}

	@Override
	public List<RegulatoryIngestionFrameworkResponseDto> findAllFrameworks() {
		return regulatoryIngestionServiceClient.findAllFrameworks();
	}

	@Override
	public void deleteFramework(UUID id) {
		regulatoryIngestionServiceClient.deleteFramework(id);
	}

	@Override
	public UUID createFile(RegulatoryIngestionFileRequestDto request) {
		return regulatoryIngestionServiceClient.createFile(request);
	}

	@Override
	public List<RegulatoryIngestionFileResponseDto> findAllFiles() {
		return regulatoryIngestionServiceClient.findAllFiles();
	}

	@Override
	public void deleteFile(UUID id) {
		regulatoryIngestionServiceClient.deleteFile(id);
	}

	@Override
	public void storeFileContent(UUID id, RegulatoryIngestionFileContentRequestDto request) {
		regulatoryIngestionServiceClient.storeFileContent(id, request.file(), request.storedBy());
	}

	@Override
	public RegulatoryIngestionFileContentResponseDto findFileContent(UUID id) {
		return regulatoryIngestionServiceClient.findFileContent(id);
	}

	@Override
	public UUID createRequirement(RegulatoryIngestionRequirementRequestDto request) {
		return regulatoryIngestionServiceClient.createRequirement(request);
	}

	@Override
	public List<RegulatoryIngestionRequirementResponseDto> findAllRequirements() {
		return regulatoryIngestionServiceClient.findAllRequirements();
	}

	@Override
	public void deleteRequirement(UUID id) {
		regulatoryIngestionServiceClient.deleteRequirement(id);
	}

}
