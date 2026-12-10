package io.github.gracegrc.adminconsoleservice.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

@ExtendWith(MockitoExtension.class)
class RegulatoryAuthorityServiceImplTest {

	private static final UUID ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	private static final UUID PARENT_ID = UUID.fromString("8a1b2c3d-4e5f-4a6b-9c7d-0e1f2a3b4c5d");

	private static final RegulatoryAuthorityRequestDto REQUEST = new RegulatoryAuthorityRequestDto("EBA", "EU");

	private static final RegulatoryIngestionAuthorityRequestDto CALLED_SERVICE_REQUEST = new RegulatoryIngestionAuthorityRequestDto(
			"EBA", "EU", "admin-console");

	private static final RegulatoryAuthorityUpdateRequestDto UPDATE_REQUEST = new RegulatoryAuthorityUpdateRequestDto(
			"EBA", "EU", false);

	private static final RegulatoryApiAuthorityUpdateRequestDto CALLED_SERVICE_UPDATE_REQUEST = new RegulatoryApiAuthorityUpdateRequestDto(
			"EBA", "EU", false);

	@Mock
	private RegulatoryIngestionService regulatoryIngestionService;

	@Mock
	private RegulatoryApiService regulatoryApiService;

	@InjectMocks
	private RegulatoryAuthorityServiceImpl regulatoryAuthorityService;

	@Test
	void createAuthoritySendsItWithCreatedByAdminConsoleAndReturnsTheNewId() {
		given(regulatoryIngestionService.createAuthority(CALLED_SERVICE_REQUEST)).willReturn(ID);

		assertThat(regulatoryAuthorityService.createAuthority(REQUEST)).isEqualTo(ID);
	}

	@Test
	void createAuthorityThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		given(regulatoryIngestionService.createAuthority(CALLED_SERVICE_REQUEST)).willThrow(notFound);

		assertThatThrownBy(() -> regulatoryAuthorityService.createAuthority(REQUEST)).isSameAs(notFound);
	}

	@Test
	void updateAuthoritySendsEveryField() {
		regulatoryAuthorityService.updateAuthority(ID, UPDATE_REQUEST);

		then(regulatoryApiService).should().updateAuthority(ID, CALLED_SERVICE_UPDATE_REQUEST);
	}

	@Test
	void deleteAuthorityDeletesItThroughTheCalledService() {
		regulatoryAuthorityService.deleteAuthority(ID);

		then(regulatoryIngestionService).should().deleteAuthority(ID);
	}

	@Test
	void deleteAuthorityThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		willThrow(notFound).given(regulatoryIngestionService).deleteAuthority(ID);

		assertThatThrownBy(() -> regulatoryAuthorityService.deleteAuthority(ID)).isSameAs(notFound);
	}

	private static HttpClientErrorException notFound() {
		return HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, new byte[0], null);
	}

}
