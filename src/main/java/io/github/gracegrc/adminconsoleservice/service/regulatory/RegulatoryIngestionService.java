package io.github.gracegrc.adminconsoleservice.service.regulatory;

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

public interface RegulatoryIngestionService {

	UUID createAuthority(RegulatoryIngestionAuthorityRequestDto request);

	List<RegulatoryIngestionAuthorityResponseDto> findAllAuthorities();

	void deleteAuthority(UUID id);

	UUID createFramework(RegulatoryIngestionFrameworkRequestDto request);

	List<RegulatoryIngestionFrameworkResponseDto> findAllFrameworks();

	void deleteFramework(UUID id);

	UUID createFile(RegulatoryIngestionFileRequestDto request);

	List<RegulatoryIngestionFileResponseDto> findAllFiles();

	void deleteFile(UUID id);

	void storeFileContent(UUID id, RegulatoryIngestionFileContentRequestDto request);

	RegulatoryIngestionFileContentResponseDto findFileContent(UUID id);

	UUID createRequirement(RegulatoryIngestionRequirementRequestDto request);

	List<RegulatoryIngestionRequirementResponseDto> findAllRequirements();

	void deleteRequirement(UUID id);

}
