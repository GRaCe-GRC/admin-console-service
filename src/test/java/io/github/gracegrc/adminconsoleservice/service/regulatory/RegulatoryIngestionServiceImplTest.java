package io.github.gracegrc.adminconsoleservice.service.regulatory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import io.github.gracegrc.adminconsoleservice.boot.client.RegulatoryIngestionServiceClient;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.IngestionStatus;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityResponseDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFileRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionAuthorityResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileContentResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFileResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFrameworkRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFrameworkResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionRequirementRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionRequirementResponseDto;
import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class RegulatoryIngestionServiceImplTest {

	private static final UUID ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	private static final Instant CREATED_AT = Instant.parse("2026-10-01T10:15:30Z");

	private static final RegulatoryIngestionAuthorityResponseDto INGESTION_AUTHORITY = new RegulatoryIngestionAuthorityResponseDto(
			ID, "EBA", "EU", CREATED_AT, true, "admin-console");

	private static final RegulatoryAuthorityResponseDto AUTHORITY = new RegulatoryAuthorityResponseDto(ID, "EBA", "EU",
			CREATED_AT, true, "admin-console");

	@Mock
	private RegulatoryIngestionServiceClient regulatoryIngestionServiceClient;

	@InjectMocks
	private RegulatoryIngestionServiceImpl regulatoryIngestionService;

	@Test
	void createAuthoritySendsTheRequestWithCreatedByAdminConsole() {
		given(regulatoryIngestionServiceClient
			.createAuthority(new RegulatoryIngestionAuthorityRequestDto("EBA", "EU", "admin-console")))
			.willReturn(ID);

		assertThat(regulatoryIngestionService.createAuthority(new RegulatoryAuthorityRequestDto("EBA", "EU")))
			.isEqualTo(ID);
	}

	@Test
	void findAllAuthoritiesMapsTheListFromTheClient() {
		given(regulatoryIngestionServiceClient.findAllAuthorities()).willReturn(List.of(INGESTION_AUTHORITY));

		assertThat(regulatoryIngestionService.findAllAuthorities()).containsExactly(AUTHORITY);
	}

	@Test
	void deleteAuthorityAsksTheClientToDeleteIt() {
		regulatoryIngestionService.deleteAuthority(ID);

		then(regulatoryIngestionServiceClient).should().deleteAuthority(ID);
	}

	@Test
	void createFrameworkSendsTheRequestWithCreatedByAdminConsole() {
		UUID frameworkId = UUID.fromString("8a1b2c3d-4e5f-4a6b-9c7d-0e1f2a3b4c5d");
		given(regulatoryIngestionServiceClient
			.createFramework(new RegulatoryIngestionFrameworkRequestDto(ID, "DORA", "DORA", null, "admin-console")))
			.willReturn(frameworkId);

		assertThat(regulatoryIngestionService.createFramework(new RegulatoryFrameworkRequestDto(ID, "DORA", "DORA", null)))
			.isEqualTo(frameworkId);
	}

	@Test
	void findAllFrameworksReturnsTheFrameworksFromTheClient() {
		List<RegulatoryIngestionFrameworkResponseDto> frameworks = List.of(new RegulatoryIngestionFrameworkResponseDto(
				UUID.randomUUID(), ID, "DORA", null, null, true, CREATED_AT, "admin-console"));
		given(regulatoryIngestionServiceClient.findAllFrameworks()).willReturn(frameworks);

		assertThat(regulatoryIngestionService.findAllFrameworks()).isEqualTo(frameworks);
	}

	@Test
	void deleteFrameworkAsksTheClientToDeleteIt() {
		regulatoryIngestionService.deleteFramework(ID);

		then(regulatoryIngestionServiceClient).should().deleteFramework(ID);
	}

	@Test
	void findAllFilesReturnsTheFilesFromTheClient() {
		List<RegulatoryIngestionFileResponseDto> files = List.of(new RegulatoryIngestionFileResponseDto(UUID.randomUUID(),
				ID, "DORA", null, null, null, IngestionStatus.AWAITING_CONTENT, null, null, null, null, CREATED_AT,
				"admin-console"));
		given(regulatoryIngestionServiceClient.findAllFiles()).willReturn(files);

		assertThat(regulatoryIngestionService.findAllFiles()).isEqualTo(files);
	}

	@Test
	void createFileSendsTheRequestWithCreatedByAdminConsole() {
		UUID fileId = UUID.fromString("9b2c3d4e-5f60-4b7c-8d9e-1f2a3b4c5d6e");
		LocalDate publicationDate = LocalDate.parse("2022-12-27");
		given(regulatoryIngestionServiceClient.createFile(new RegulatoryIngestionFileRequestDto(ID, "DORA",
				"https://example.org/dora", "OJ L 333", publicationDate, "admin-console")))
			.willReturn(fileId);

		assertThat(regulatoryIngestionService.createFile(
				new RegulatoryFileRequestDto(ID, "DORA", "https://example.org/dora", "OJ L 333", publicationDate)))
			.isEqualTo(fileId);
	}

	@Test
	void deleteFileAsksTheClientToDeleteIt() {
		regulatoryIngestionService.deleteFile(ID);

		then(regulatoryIngestionServiceClient).should().deleteFile(ID);
	}

	@Test
	void storeFileContentSendsTheFileWithStoredByAdminConsole() {
		MockMultipartFile file = new MockMultipartFile("file", "dora.pdf", "application/pdf", new byte[] { 1 });

		regulatoryIngestionService.storeFileContent(ID, file);

		then(regulatoryIngestionServiceClient).should().storeFileContent(ID, file, "admin-console");
	}

	@Test
	void findFileContentReturnsTheContentFromTheClient() {
		RegulatoryIngestionFileContentResponseDto content = new RegulatoryIngestionFileContentResponseDto(
				new ByteArrayInputStream(new byte[] { 1 }), new HttpHeaders());
		given(regulatoryIngestionServiceClient.findFileContent(ID)).willReturn(content);

		assertThat(regulatoryIngestionService.findFileContent(ID)).isSameAs(content);
	}

	@Test
	void findAllRequirementsReturnsTheRequirementsFromTheClient() {
		List<RegulatoryIngestionRequirementResponseDto> requirements = List.of(new RegulatoryIngestionRequirementResponseDto(
				UUID.randomUUID(), ID, null, "Art. 5", null, null, CREATED_AT, "admin-console"));
		given(regulatoryIngestionServiceClient.findAllRequirements()).willReturn(requirements);

		assertThat(regulatoryIngestionService.findAllRequirements()).isEqualTo(requirements);
	}

	@Test
	void createRequirementSendsTheRequestWithCreatedByAdminConsole() {
		UUID requirementId = UUID.fromString("5d6e7f80-1a2b-4c3d-8e4f-5a6b7c8d9e0f");
		UUID parentId = UUID.fromString("6e7f8091-2b3c-4d4e-9f50-6b7c8d9e0f1a");
		given(regulatoryIngestionServiceClient.createRequirement(new RegulatoryIngestionRequirementRequestDto(ID,
				parentId, "Art. 5(2)", "Governance", "Financial entities shall...", "admin-console")))
			.willReturn(requirementId);

		assertThat(regulatoryIngestionService.createRequirement(new RegulatoryRequirementRequestDto(ID, parentId,
				"Art. 5(2)", "Governance", "Financial entities shall...")))
			.isEqualTo(requirementId);
	}

	@Test
	void deleteRequirementAsksTheClientToDeleteIt() {
		regulatoryIngestionService.deleteRequirement(ID);

		then(regulatoryIngestionServiceClient).should().deleteRequirement(ID);
	}
}
