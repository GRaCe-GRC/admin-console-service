package io.github.gracegrc.adminconsoleservice.domain.model.dto;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public record RegulatoryFileContentRequestDto(@NotNull MultipartFile file) {
}
