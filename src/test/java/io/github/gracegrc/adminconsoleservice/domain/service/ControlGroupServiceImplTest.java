package io.github.gracegrc.adminconsoleservice.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlGroupRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlGroupUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.control.ControlApiService;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlGroupRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlGroupUpdateRequestDto;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

@ExtendWith(MockitoExtension.class)
class ControlGroupServiceImplTest {

	private static final UUID ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	private static final UUID PARENT_ID = UUID.fromString("8a1b2c3d-4e5f-4a6b-9c7d-0e1f2a3b4c5d");

	private static final ControlGroupRequestDto REQUEST = new ControlGroupRequestDto(
			PARENT_ID, "AC-1", "Policy and Procedures");

	private static final ControlApiControlGroupRequestDto CALLED_SERVICE_REQUEST = new ControlApiControlGroupRequestDto(
			PARENT_ID, "AC-1", "Policy and Procedures", "admin-console");

	private static final ControlGroupUpdateRequestDto UPDATE_REQUEST = new ControlGroupUpdateRequestDto(
			null, "AC", "Access Control");

	private static final ControlApiControlGroupUpdateRequestDto CALLED_SERVICE_UPDATE_REQUEST = new ControlApiControlGroupUpdateRequestDto(
			null, "AC", "Access Control");

	@Mock
	private ControlApiService controlApiService;

	@InjectMocks
	private ControlGroupServiceImpl controlGroupService;

	@Test
	void createControlGroupSendsItWithCreatedByAdminConsoleAndReturnsTheNewId() {
		given(controlApiService.createControlGroup(CALLED_SERVICE_REQUEST)).willReturn(ID);

		assertThat(controlGroupService.createControlGroup(REQUEST)).isEqualTo(ID);
	}

	@Test
	void createControlGroupThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		given(controlApiService.createControlGroup(CALLED_SERVICE_REQUEST)).willThrow(notFound);

		assertThatThrownBy(() -> controlGroupService.createControlGroup(REQUEST)).isSameAs(notFound);
	}

	@Test
	void updateControlGroupSendsEveryField() {
		controlGroupService.updateControlGroup(ID, UPDATE_REQUEST);

		then(controlApiService).should().updateControlGroup(ID, CALLED_SERVICE_UPDATE_REQUEST);
	}

	@Test
	void deleteControlGroupDeletesItThroughTheCalledService() {
		controlGroupService.deleteControlGroup(ID);

		then(controlApiService).should().deleteControlGroup(ID);
	}

	@Test
	void deleteControlGroupThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		willThrow(notFound).given(controlApiService).deleteControlGroup(ID);

		assertThatThrownBy(() -> controlGroupService.deleteControlGroup(ID)).isSameAs(notFound);
	}

	private static HttpClientErrorException notFound() {
		return HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, new byte[0], null);
	}

}
