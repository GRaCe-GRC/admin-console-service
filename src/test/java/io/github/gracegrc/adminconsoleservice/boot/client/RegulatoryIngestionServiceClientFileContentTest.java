package io.github.gracegrc.adminconsoleservice.boot.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import io.github.gracegrc.adminconsoleservice.boot.RegulatoryIngestionServiceConfig;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionStatus;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@RestClientTest(RegulatoryIngestionServiceClient.class)
@Import(RegulatoryIngestionServiceConfig.class)
@TestPropertySource(properties = "regulatory-ingestion-service.base-url=http://ingestion.test")
class RegulatoryIngestionServiceClientFileContentTest {

	private static final UUID FILE_ID = UUID.fromString("9b2c3d4e-5f60-4b7c-8d9e-1f2a3b4c5d6e");

	private static final String CONTENT_URL = "http://ingestion.test/api/v1/files/" + FILE_ID + "/content";

	private static final byte[] PDF = "%PDF-1.4\nregulation\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);

	private static final String SHA256 = "b2afb475952990a9b62d9fc2969c9c67255463c5303ab993c8a9ad1ae6194622";

	private static final String DISPOSITION = "attachment; filename=\"Verordnung ueber DORA.pdf\"; "
			+ "filename*=UTF-8''Verordnung%20%C3%BCber%20DORA.pdf";

	private static final MockMultipartFile FILE = new MockMultipartFile("file", "dora.pdf", "application/pdf", PDF);

	@Autowired
	private RegulatoryIngestionServiceClient client;

	@Autowired
	private MockRestServiceServer server;

	@AfterEach
	void verifyAllRequestsWereMade() {
		server.verify();
	}

	@Test
	void storeFileContentPostsTheFileAndStoredByAsMultipart() {
		MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
		parts.add("file", new ByteArrayResource(PDF));
		parts.add("storedBy", "admin-console");
		server.expect(requestTo(CONTENT_URL))
			.andExpect(method(HttpMethod.POST))
			.andExpect(content().contentTypeCompatibleWith(MediaType.MULTIPART_FORM_DATA))
			.andExpect(content().multipartData(parts))
			.andExpect(request -> assertThat(((MockClientHttpRequest) request).getBodyAsString())
				.contains("Content-Disposition: form-data; name=\"file\"; filename=\"dora.pdf\"")
				.contains("Content-Type: application/pdf"))
			.andRespond(withStatus(HttpStatus.CREATED).location(URI.create(CONTENT_URL)));

		client.storeFileContent(FILE_ID, FILE, "admin-console");
	}

	@Test
	void storeFileContentOfTheStoredContentAcceptsNoContent() {
		server.expect(requestTo(CONTENT_URL)).andExpect(method(HttpMethod.POST)).andRespond(withNoContent());

		client.storeFileContent(FILE_ID, FILE, "admin-console");
	}

	@Test
	void storeFileContentWithoutAContentTypeSendsThePartWithoutOne() {
		MockMultipartFile file = new MockMultipartFile("file", "notes", null, PDF);
		server.expect(requestTo(CONTENT_URL))
			.andExpect(request -> assertThat(((MockClientHttpRequest) request).getBodyAsString())
				.contains("Content-Disposition: form-data; name=\"file\"; filename=\"notes\"")
				.doesNotContain("Content-Type: application/pdf"))
			.andRespond(withNoContent());

		client.storeFileContent(FILE_ID, file, "admin-console");
	}

	@Test
	void storeFileContentOfOtherContentKeepsTheConflict() {
		String problem = "{\"status\":409,\"detail\":\"File " + FILE_ID
				+ " already has content. Create a new file for a new version.\"}";
		server.expect(requestTo(CONTENT_URL))
			.andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem));

		assertThatThrownBy(() -> client.storeFileContent(FILE_ID, FILE, "admin-console"))
			.isInstanceOfSatisfying(HttpClientErrorException.class, ex -> {
				assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
				assertThat(ex.getResponseBodyAsString()).isEqualTo(problem);
			});
	}

	@Test
	void storeFileContentOfANonPdfKeepsTheUnsupportedMediaType() {
		String problem = "{\"status\":415,\"detail\":\"Only PDF files are accepted.\"}";
		server.expect(requestTo(CONTENT_URL))
			.andRespond(withStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE).contentType(MediaType.APPLICATION_PROBLEM_JSON)
				.body(problem));

		assertThatThrownBy(() -> client.storeFileContent(FILE_ID, FILE, "admin-console"))
			.isInstanceOfSatisfying(HttpClientErrorException.class, ex -> {
				assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
				assertThat(ex.getResponseBodyAsString()).isEqualTo(problem);
			});
	}

	@Test
	void storeFileContentWhenTheIngestionServiceFailsThrowsAServerError() {
		server.expect(requestTo(CONTENT_URL)).andRespond(withServerError());

		assertThatThrownBy(() -> client.storeFileContent(FILE_ID, FILE, "admin-console"))
			.isInstanceOf(HttpServerErrorException.class);
	}

	@Test
	void storeFileContentWhenTheIngestionServiceIsUnreachableThrowsResourceAccess() {
		server.expect(requestTo(CONTENT_URL)).andRespond(withException(new IOException("Connection refused")));

		assertThatThrownBy(() -> client.storeFileContent(FILE_ID, FILE, "admin-console"))
			.isInstanceOf(ResourceAccessException.class);
	}

	@Test
	void findFileContentReturnsTheBodyAndTheContentHeadersOnly() throws IOException {
		server.expect(requestTo(CONTENT_URL))
			.andExpect(method(HttpMethod.GET))
			.andRespond(withSuccess(PDF, MediaType.APPLICATION_PDF).headers(contentHeaders()));

		RegulatoryIngestionFileContentResponseDto content = client.findFileContent(FILE_ID);

		try (InputStream body = content.content()) {
			assertThat(body.readAllBytes()).isEqualTo(PDF);
		}
		assertThat(content.headers().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
		assertThat(content.headers().getContentLength()).isEqualTo(PDF.length);
		assertThat(content.headers().getETag()).isEqualTo("\"" + SHA256 + "\"");
		assertThat(content.headers().getFirst(HttpHeaders.CONTENT_DISPOSITION)).isEqualTo(DISPOSITION);
		assertThat(content.headers().containsHeader("X-Upstream")).isFalse();
	}

	@Test
	void findFileContentOfAFileWithoutContentKeepsTheNotFound() {
		String problem = "{\"status\":404,\"detail\":\"File " + FILE_ID + " has no content.\"}";
		server.expect(requestTo(CONTENT_URL))
			.andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem));

		assertThatThrownBy(() -> client.findFileContent(FILE_ID))
			.isInstanceOfSatisfying(HttpClientErrorException.class, ex -> {
				assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
				assertThat(ex.getResponseBodyAsString()).isEqualTo(problem);
				assertThat(ex.getResponseHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
			});
	}

	@Test
	void findFileContentWhenTheIngestionServiceFailsThrowsAServerError() {
		server.expect(requestTo(CONTENT_URL)).andRespond(withStatus(HttpStatus.BAD_GATEWAY));

		assertThatThrownBy(() -> client.findFileContent(FILE_ID))
			.isInstanceOfSatisfying(HttpServerErrorException.class,
					ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY));
	}

	@Test
	void findFileContentWhenTheIngestionServiceIsUnreachableThrowsResourceAccess() {
		server.expect(requestTo(CONTENT_URL)).andRespond(withException(new IOException("Connection refused")));

		assertThatThrownBy(() -> client.findFileContent(FILE_ID)).isInstanceOf(ResourceAccessException.class);
	}

	@Test
	void findAllFilesReadsTheStorageFieldsAndAnUnknownStatus() {
		server.expect(requestTo("http://ingestion.test/api/v1/files"))
			.andRespond(withSuccess("[{\"id\":\"" + FILE_ID + "\",\"title\":\"DORA\",\"ingestionStatus\":\"INGESTED\","
					+ "\"objectKey\":\"files/" + FILE_ID + "/" + SHA256 + ".pdf\",\"contentType\":\"application/pdf\","
					+ "\"sizeBytes\":26,\"sha256\":\"" + SHA256 + "\",\"originalFileName\":\"dora.pdf\","
					+ "\"storedAt\":\"2026-10-02T08:00:00Z\"},"
					+ "{\"id\":\"" + FILE_ID + "\",\"title\":\"Later\",\"ingestionStatus\":\"ARCHIVED\"}]",
					MediaType.APPLICATION_JSON));

		assertThat(client.findAllFiles())
			.extracting(RegulatoryIngestionFileResponseDto::ingestionStatus, RegulatoryIngestionFileResponseDto::contentType,
					RegulatoryIngestionFileResponseDto::sizeBytes, RegulatoryIngestionFileResponseDto::originalFileName,
					RegulatoryIngestionFileResponseDto::storedAt)
			.containsExactly(
					tuple(RegulatoryIngestionStatus.INGESTED, "application/pdf", 26L, "dora.pdf",
							Instant.parse("2026-10-02T08:00:00Z")),
					tuple(RegulatoryIngestionStatus.UNKNOWN, null, null, null, null));
	}

	private static HttpHeaders contentHeaders() {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentLength(PDF.length);
		headers.setETag("\"" + SHA256 + "\"");
		headers.set(HttpHeaders.CONTENT_DISPOSITION, DISPOSITION);
		headers.set("X-Upstream", "ingestion");
		return headers;
	}

}
