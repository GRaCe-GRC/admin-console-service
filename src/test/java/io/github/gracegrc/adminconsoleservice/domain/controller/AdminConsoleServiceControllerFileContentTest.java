package io.github.gracegrc.adminconsoleservice.domain.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.domain.service.ControlGroupService;
import io.github.gracegrc.adminconsoleservice.domain.service.ControlService;
import io.github.gracegrc.adminconsoleservice.domain.service.DashboardService;
import io.github.gracegrc.adminconsoleservice.domain.service.MappingService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryAuthorityService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryFileService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryFrameworkService;
import io.github.gracegrc.adminconsoleservice.domain.service.RegulatoryRequirementService;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.util.unit.DataSize;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

@WebMvcTest(AdminConsoleServiceController.class)
class AdminConsoleServiceControllerFileContentTest {

	private static final UUID ID = UUID.fromString("9b2c3d4e-5f60-4b7c-8d9e-1f2a3b4c5d6e");

	private static final byte[] PDF = "%PDF-1.4\nregulation\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);

	private static final String SHA256 = "b2afb475952990a9b62d9fc2969c9c67255463c5303ab993c8a9ad1ae6194622";

	private static final MockMultipartFile FILE = new MockMultipartFile("file", "dora.pdf", "application/pdf", PDF);

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private DashboardService dashboardService;

	@MockitoBean
	private RegulatoryAuthorityService regulatoryAuthorityService;

	@MockitoBean
	private RegulatoryFrameworkService regulatoryFrameworkService;

	@MockitoBean
	private RegulatoryFileService regulatoryFileService;

	@MockitoBean
	private RegulatoryRequirementService regulatoryRequirementService;

	@MockitoBean
	private ControlGroupService controlGroupService;

	@MockitoBean
	private ControlService controlService;

	@MockitoBean
	private MappingService mappingService;

	private MockMvcTester.MockMultipartMvcRequestBuilder upload() {
		return mvc.post().uri("/api/dashboard/files/{id}/content", ID).multipart().file(FILE);
	}

	@Test
	void postPassesTheFileToTheIngestionServiceAndReturnsNoContent() throws Exception {
		assertThat(upload()).hasStatus(HttpStatus.NO_CONTENT).body().isEmpty();

		ArgumentCaptor<RegulatoryFileContentRequestDto> request = ArgumentCaptor
			.forClass(RegulatoryFileContentRequestDto.class);
		then(regulatoryFileService).should().storeFileContent(eq(ID), request.capture());
		MultipartFile file = request.getValue().file();
		assertThat(file.getOriginalFilename()).isEqualTo("dora.pdf");
		assertThat(file.getContentType()).isEqualTo("application/pdf");
		assertThat(file.getBytes()).isEqualTo(PDF);
	}

	@Test
	void postWithoutAFileReturnsBadRequestWithoutCallingTheIngestionService() {
		assertThat(mvc.post().uri("/api/dashboard/files/{id}/content", ID).multipart())
			.hasStatus(HttpStatus.BAD_REQUEST)
			.bodyJson()
			.isLenientlyEqualTo("{\"status\":400,\"errors\":{\"file\":\"must not be null\"}}");
		then(regulatoryFileService).shouldHaveNoInteractions();
	}

	@Test
	void postWithoutAMultipartBodyReturnsUnsupportedMediaType() {
		assertThat(mvc.post()
			.uri("/api/dashboard/files/{id}/content", ID)
			.contentType(MediaType.APPLICATION_JSON)
			.content("{}")).hasStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
		then(regulatoryFileService).shouldHaveNoInteractions();
	}

	@Test
	void postWithAMalformedIdReturnsBadRequest() {
		assertThat(mvc.post().uri("/api/dashboard/files/not-a-uuid/content").multipart().file(FILE))
			.hasStatus(HttpStatus.BAD_REQUEST);
		then(regulatoryFileService).shouldHaveNoInteractions();
	}

	@Test
	void postOfAnEmptyFileReturnsTheBadRequestUnchanged() {
		assertClientErrorIsReturnedUnchanged(HttpStatus.BAD_REQUEST,
				"{\"title\":\"Bad Request\",\"status\":400,\"detail\":\"Invalid request content.\","
						+ "\"errors\":{\"file\":\"must not be empty\"}}");
	}

	@Test
	void postForAnUnknownFileReturnsTheNotFoundUnchanged() {
		assertClientErrorIsReturnedUnchanged(HttpStatus.NOT_FOUND,
				"{\"title\":\"Not Found\",\"status\":404,\"detail\":\"File " + ID + " not found\"}");
	}

	@Test
	void postOfOtherContentReturnsTheConflictUnchanged() {
		assertClientErrorIsReturnedUnchanged(HttpStatus.CONFLICT, "{\"title\":\"Conflict\",\"status\":409,"
				+ "\"detail\":\"File " + ID + " already has content. Create a new file for a new version.\"}");
	}

	@Test
	void postOfATooLargeFileForTheIngestionServiceReturnsItsContentTooLargeUnchanged() {
		assertClientErrorIsReturnedUnchanged(HttpStatus.CONTENT_TOO_LARGE,
				"{\"title\":\"Content Too Large\",\"status\":413,\"detail\":\"The file is larger than 50 MB.\"}");
	}

	@Test
	void postOfANonPdfReturnsTheUnsupportedMediaTypeUnchanged() {
		assertClientErrorIsReturnedUnchanged(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "{\"title\":\"Unsupported Media Type\","
				+ "\"status\":415,\"detail\":\"Only PDF files are accepted.\"}");
	}

	@Test
	void postOverTheMultipartLimitReturnsContentTooLargeWithTheConfiguredLimit() {
		willThrow(new MaxUploadSizeExceededException(DataSize.ofMegabytes(50).toBytes()))
			.given(regulatoryFileService)
			.storeFileContent(eq(ID), any());

		assertThat(upload()).hasStatus(HttpStatus.CONTENT_TOO_LARGE)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyJson()
			.isLenientlyEqualTo("{\"status\":413,\"detail\":\"The file is larger than 50 MB.\"}");
	}

	@Test
	void postWhenTheIngestionServiceFailsReturnsBadGateway() {
		String problem = "{\"status\":502,\"detail\":\"S3 failed: Unable to execute HTTP request\"}";
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
		willThrow(HttpServerErrorException.create(HttpStatus.BAD_GATEWAY, "Bad Gateway", headers,
				problem.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8))
			.given(regulatoryFileService)
			.storeFileContent(eq(ID), any());

		assertThat(upload()).hasStatus(HttpStatus.BAD_GATEWAY)
			.bodyJson()
			.isLenientlyEqualTo("{\"status\":502,\"detail\":\"The regulatory ingestion service returned 502\"}");
	}

	@Test
	void postWhenTheIngestionServiceIsUnreachableReturnsBadGateway() {
		willThrow(new ResourceAccessException("Connection refused")).given(regulatoryFileService)
			.storeFileContent(eq(ID), any());

		assertThat(upload()).hasStatus(HttpStatus.BAD_GATEWAY)
			.bodyJson()
			.isLenientlyEqualTo("{\"status\":502,\"detail\":\"The regulatory ingestion service is unavailable\"}");
	}

	@Test
	void getStreamsTheContentWithTheIngestionServiceHeaders() {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PDF);
		headers.setContentLength(PDF.length);
		headers.setETag("\"" + SHA256 + "\"");
		headers.set(HttpHeaders.CONTENT_DISPOSITION,
				"attachment; filename=\"Verordnung ueber DORA.pdf\"; filename*=UTF-8''Verordnung%20%C3%BCber%20DORA.pdf");
		given(regulatoryFileService.findFileContent(ID))
			.willReturn(new RegulatoryFileContentResponseDto(new ByteArrayInputStream(PDF), headers));

		assertThat(mvc.get().uri("/api/dashboard/files/{id}/content", ID)).hasStatusOk()
			.hasContentType(MediaType.APPLICATION_PDF)
			.hasHeader(HttpHeaders.CONTENT_LENGTH, String.valueOf(PDF.length))
			.hasHeader(HttpHeaders.ETAG, "\"" + SHA256 + "\"")
			.hasHeader(HttpHeaders.CONTENT_DISPOSITION,
					"attachment; filename=\"Verordnung ueber DORA.pdf\"; filename*=UTF-8''Verordnung%20%C3%BCber%20DORA.pdf")
			.body()
			.isEqualTo(PDF);
	}

	@Test
	void getOfAFileWithoutContentReturnsTheNotFoundUnchanged() {
		String problem = "{\"title\":\"Not Found\",\"status\":404,\"detail\":\"File " + ID + " has no content.\"}";
		given(regulatoryFileService.findFileContent(ID)).willThrow(clientError(HttpStatus.NOT_FOUND, problem));

		assertThat(mvc.get().uri("/api/dashboard/files/{id}/content", ID)).hasStatus(HttpStatus.NOT_FOUND)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyText()
			.isEqualTo(problem);
	}

	@Test
	void getWhenTheIngestionServiceIsUnreachableReturnsBadGateway() {
		given(regulatoryFileService.findFileContent(ID)).willThrow(new ResourceAccessException("Connection refused"));

		assertThat(mvc.get().uri("/api/dashboard/files/{id}/content", ID)).hasStatus(HttpStatus.BAD_GATEWAY)
			.bodyJson()
			.isLenientlyEqualTo("{\"status\":502,\"detail\":\"The regulatory ingestion service is unavailable\"}");
	}

	private void assertClientErrorIsReturnedUnchanged(HttpStatus status, String problem) {
		willThrow(clientError(status, problem)).given(regulatoryFileService).storeFileContent(eq(ID), any());

		assertThat(upload()).hasStatus(status)
			.hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
			.bodyText()
			.isEqualTo(problem);
	}

	private static HttpClientErrorException clientError(HttpStatus status, String problem) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
		return HttpClientErrorException.create(status, status.getReasonPhrase(), headers,
				problem.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
	}

}
