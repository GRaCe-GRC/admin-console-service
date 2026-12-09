package io.github.gracegrc.adminconsoleservice.service.model.dto;

import java.io.InputStream;
import org.springframework.http.HttpHeaders;

public record RegulatoryIngestionFileContentResponseDto(InputStream content, HttpHeaders headers) {
}
