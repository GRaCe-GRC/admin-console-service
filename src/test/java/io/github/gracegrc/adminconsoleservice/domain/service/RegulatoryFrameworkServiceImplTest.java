package io.github.gracegrc.adminconsoleservice.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiFrameworkUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionFrameworkRequestDto;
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
class RegulatoryFrameworkServiceImplTest {

	private static final UUID ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	private static final UUID PARENT_ID = UUID.fromString("8a1b2c3d-4e5f-4a6b-9c7d-0e1f2a3b4c5d");

	private static final RegulatoryFrameworkRequestDto REQUEST = new RegulatoryFrameworkRequestDto(
			PARENT_ID, "Digital Operational Resilience Act", "DORA", "Regulation (EU) 2022/2554");

	private static final RegulatoryIngestionFrameworkRequestDto CALLED_SERVICE_REQUEST = new RegulatoryIngestionFrameworkRequestDto(
			PARENT_ID, "Digital Operational Resilience Act", "DORA", "Regulation (EU) 2022/2554", "admin-console");

	private static final RegulatoryFrameworkUpdateRequestDto UPDATE_REQUEST = new RegulatoryFrameworkUpdateRequestDto(
			"DORA", "DORA", null, true);

	private static final RegulatoryApiFrameworkUpdateRequestDto CALLED_SERVICE_UPDATE_REQUEST = new RegulatoryApiFrameworkUpdateRequestDto(
			"DORA", "DORA", null, true);

	@Mock
	private RegulatoryIngestionService regulatoryIngestionService;

	@Mock
	private RegulatoryApiService regulatoryApiService;

	@InjectMocks
	private RegulatoryFrameworkServiceImpl regulatoryFrameworkService;

	@Test
	void createFrameworkSendsItWithCreatedByAdminConsoleAndReturnsTheNewId() {
		given(regulatoryIngestionService.createFramework(CALLED_SERVICE_REQUEST)).willReturn(ID);

		assertThat(regulatoryFrameworkService.createFramework(REQUEST)).isEqualTo(ID);
	}

	@Test
	void createFrameworkThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		given(regulatoryIngestionService.createFramework(CALLED_SERVICE_REQUEST)).willThrow(notFound);

		assertThatThrownBy(() -> regulatoryFrameworkService.createFramework(REQUEST)).isSameAs(notFound);
	}

	@Test
	void updateFrameworkSendsEveryField() {
		regulatoryFrameworkService.updateFramework(ID, UPDATE_REQUEST);

		then(regulatoryApiService).should().updateFramework(ID, CALLED_SERVICE_UPDATE_REQUEST);
	}

	@Test
	void deleteFrameworkDeletesItThroughTheCalledService() {
		regulatoryFrameworkService.deleteFramework(ID);

		then(regulatoryIngestionService).should().deleteFramework(ID);
	}

	@Test
	void deleteFrameworkThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		willThrow(notFound).given(regulatoryIngestionService).deleteFramework(ID);

		assertThatThrownBy(() -> regulatoryFrameworkService.deleteFramework(ID)).isSameAs(notFound);
	}

	private static HttpClientErrorException notFound() {
		return HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, new byte[0], null);
	}

}
