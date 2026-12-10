package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.mapper.RegulatoryFileMapper;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RegulatoryFileServiceImpl implements RegulatoryFileService {

	private final RegulatoryIngestionService regulatoryIngestionService;

	private final RegulatoryApiService regulatoryApiService;

	public RegulatoryFileServiceImpl(RegulatoryIngestionService regulatoryIngestionService,
			RegulatoryApiService regulatoryApiService) {
		this.regulatoryIngestionService = regulatoryIngestionService;
		this.regulatoryApiService = regulatoryApiService;
	}

	@Override
	public UUID createFile(RegulatoryFileRequestDto request) {
		return regulatoryIngestionService.createFile(RegulatoryFileMapper.toIngestionRequest(request));
	}

	@Override
	public void updateFile(UUID id, RegulatoryFileUpdateRequestDto request) {
		regulatoryApiService.updateFile(id, RegulatoryFileMapper.toRegulatoryApiUpdateRequest(request));
	}

	@Override
	public void deleteFile(UUID id) {
		regulatoryIngestionService.deleteFile(id);
	}

	@Override
	public void storeFileContent(UUID id, RegulatoryFileContentRequestDto request) {
		regulatoryIngestionService.storeFileContent(id, RegulatoryFileMapper.toIngestionContentRequest(request));
	}

	@Override
	public RegulatoryFileContentResponseDto findFileContent(UUID id) {
		return RegulatoryFileMapper.toContentResponseDto(regulatoryIngestionService.findFileContent(id));
	}

}
