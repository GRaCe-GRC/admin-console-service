package io.github.gracegrc.adminconsoleservice.service.model.dto;

import org.springframework.web.multipart.MultipartFile;

public record RegulatoryIngestionFileContentRequestDto(MultipartFile file, String storedBy) {
}
