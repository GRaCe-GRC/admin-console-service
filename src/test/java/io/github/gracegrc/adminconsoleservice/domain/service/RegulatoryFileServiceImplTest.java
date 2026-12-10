package io.github.gracegrc.adminconsoleservice.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileRequestDto;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.client.HttpClientErrorException;

@ExtendWith(MockitoExtension.class)
class RegulatoryFileServiceImplTest {

	private static final UUID ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	private static final UUID PARENT_ID = UUID.fromString("8a1b2c3d-4e5f-4a6b-9c7d-0e1f2a3b4c5d");

	private static final LocalDate PUBLICATION_DATE = LocalDate.parse("2022-12-27");

	private static final RegulatoryFileRequestDto REQUEST = new RegulatoryFileRequestDto(
			PARENT_ID, "DORA", "https://example.org/dora", "OJ L 333", PUBLICATION_DATE);

	private static final RegulatoryIngestionFileRequestDto CALLED_SERVICE_REQUEST = new RegulatoryIngestionFileRequestDto(
			PARENT_ID, "DORA", "https://example.org/dora", "OJ L 333", PUBLICATION_DATE, "admin-console");

	private static final RegulatoryFileUpdateRequestDto UPDATE_REQUEST = new RegulatoryFileUpdateRequestDto(
			"DORA", null, "OJ L 333", PUBLICATION_DATE);

	private static final RegulatoryApiFileUpdateRequestDto CALLED_SERVICE_UPDATE_REQUEST = new RegulatoryApiFileUpdateRequestDto(
			"DORA", null, "OJ L 333", PUBLICATION_DATE);

	@Mock
	private RegulatoryIngestionService regulatoryIngestionService;

	@Mock
	private RegulatoryApiService regulatoryApiService;

	@InjectMocks
	private RegulatoryFileServiceImpl regulatoryFileService;

	@Test
	void createFileSendsItWithCreatedByAdminConsoleAndReturnsTheNewId() {
		given(regulatoryIngestionService.createFile(CALLED_SERVICE_REQUEST)).willReturn(ID);

		assertThat(regulatoryFileService.createFile(REQUEST)).isEqualTo(ID);
	}

	@Test
	void createFileThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		given(regulatoryIngestionService.createFile(CALLED_SERVICE_REQUEST)).willThrow(notFound);

		assertThatThrownBy(() -> regulatoryFileService.createFile(REQUEST)).isSameAs(notFound);
	}

	@Test
	void updateFileSendsEveryField() {
		regulatoryFileService.updateFile(ID, UPDATE_REQUEST);

		then(regulatoryApiService).should().updateFile(ID, CALLED_SERVICE_UPDATE_REQUEST);
	}

	@Test
	void deleteFileDeletesItThroughTheCalledService() {
		regulatoryFileService.deleteFile(ID);

		then(regulatoryIngestionService).should().deleteFile(ID);
	}

	@Test
	void deleteFileThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		willThrow(notFound).given(regulatoryIngestionService).deleteFile(ID);

		assertThatThrownBy(() -> regulatoryFileService.deleteFile(ID)).isSameAs(notFound);
	}

	@Test
	void storeFileContentSendsTheFileWithStoredByAdminConsole() {
		MockMultipartFile file = new MockMultipartFile("file", "dora.pdf", "application/pdf", new byte[] { 1 });

		regulatoryFileService.storeFileContent(ID, new RegulatoryFileContentRequestDto(file));

		then(regulatoryIngestionService).should()
			.storeFileContent(ID, new RegulatoryIngestionFileContentRequestDto(file, "admin-console"));
	}

	@Test
	void findFileContentReturnsTheStreamAndTheHeadersOfTheIngestionService() {
		InputStream content = new ByteArrayInputStream(new byte[] { 1 });
		HttpHeaders headers = new HttpHeaders();
		headers.setContentLength(1);
		given(regulatoryIngestionService.findFileContent(ID))
			.willReturn(new RegulatoryIngestionFileContentResponseDto(content, headers));

		RegulatoryFileContentResponseDto response = regulatoryFileService.findFileContent(ID);

		assertThat(response.content()).isSameAs(content);
		assertThat(response.headers()).isSameAs(headers);
	}

	@Test
	void findFileContentThrowsWhatTheIngestionServiceThrows() {
		HttpClientErrorException notFound = notFound();
		given(regulatoryIngestionService.findFileContent(ID)).willThrow(notFound);

		assertThatThrownBy(() -> regulatoryFileService.findFileContent(ID)).isSameAs(notFound);
	}

	private static HttpClientErrorException notFound() {
		return HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, new byte[0], null);
	}

}
