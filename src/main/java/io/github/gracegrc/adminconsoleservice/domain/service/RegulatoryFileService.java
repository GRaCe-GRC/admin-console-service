package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileUpdateRequestDto;
import java.util.UUID;

public interface RegulatoryFileService {

	UUID createFile(RegulatoryFileRequestDto request);

	void updateFile(UUID id, RegulatoryFileUpdateRequestDto request);

	void deleteFile(UUID id);

	void storeFileContent(UUID id, RegulatoryFileContentRequestDto request);

	RegulatoryFileContentResponseDto findFileContent(UUID id);

}
