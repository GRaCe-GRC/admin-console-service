package io.github.gracegrc.adminconsoleservice.service.regulatory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import io.github.gracegrc.adminconsoleservice.boot.client.RegulatoryApiClient;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFileUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegulatoryApiServiceImplTest {

	private static final UUID FILE_ID = UUID.fromString("9b2c3d4e-5f60-4b7c-8d9e-1f2a3b4c5d6e");

	private static final UUID ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	@Mock
	private RegulatoryApiClient regulatoryApiClient;

	@InjectMocks
	private RegulatoryApiServiceImpl regulatoryApiService;

	@Test
	void updateAuthorityPassesTheRequestToTheClient() {
		RegulatoryApiAuthorityUpdateRequestDto request = new RegulatoryApiAuthorityUpdateRequestDto("EBA", "EU", false);

		regulatoryApiService.updateAuthority(ID, request);

		then(regulatoryApiClient).should().updateAuthority(ID, request);
	}

	@Test
	void updateFrameworkPassesTheRequestToTheClient() {
		RegulatoryApiFrameworkUpdateRequestDto request = new RegulatoryApiFrameworkUpdateRequestDto("DORA", null, null,
				true);

		regulatoryApiService.updateFramework(ID, request);

		then(regulatoryApiClient).should().updateFramework(ID, request);
	}

	@Test
	void updateFilePassesTheRequestToTheClient() {
		LocalDate publicationDate = LocalDate.parse("2022-12-27");
		RegulatoryApiFileUpdateRequestDto request = new RegulatoryApiFileUpdateRequestDto("DORA",
				"https://example.org/dora", "OJ L 333", publicationDate);

		regulatoryApiService.updateFile(FILE_ID, request);

		then(regulatoryApiClient).should().updateFile(FILE_ID, request);
	}

	@Test
	void findRequirementByIdReturnsTheRequirementFromTheClient() {
		RegulatoryApiRequirementResponseDto requirement = new RegulatoryApiRequirementResponseDto(ID, FILE_ID, null,
				"Art. 5", null, null, Instant.parse("2026-10-01T10:15:30Z"), "admin-console", UpstreamReviewStatus.APPROVED,
				null, null, null);
		given(regulatoryApiClient.findRequirementById(ID)).willReturn(requirement);

		assertThat(regulatoryApiService.findRequirementById(ID)).isEqualTo(requirement);
	}

	@Test
	void updateRequirementPassesTheRequestToTheClient() {
		RegulatoryApiRequirementUpdateRequestDto request = new RegulatoryApiRequirementUpdateRequestDto("Art. 5", null,
				null);

		regulatoryApiService.updateRequirement(ID, request);

		then(regulatoryApiClient).should().updateRequirement(ID, request);
	}

	@Test
	void reviewRequirementPassesTheRequestToTheClient() {
		RegulatoryApiRequirementReviewRequestDto request = new RegulatoryApiRequirementReviewRequestDto(
				UpstreamReviewStatus.PENDING, "admin-console", "Reopened");

		regulatoryApiService.reviewRequirement(ID, request);

		then(regulatoryApiClient).should().reviewRequirement(ID, request);
	}

}
