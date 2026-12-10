package io.github.gracegrc.adminconsoleservice.domain.model.dto;

import java.io.InputStream;
import org.springframework.http.HttpHeaders;

public record RegulatoryFileContentResponseDto(InputStream content, HttpHeaders headers) {
}
