package io.github.gracegrc.adminconsoleservice.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewStatus;
import io.github.gracegrc.adminconsoleservice.service.control.ControlApiService;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

@ExtendWith(MockitoExtension.class)
class ControlServiceImplTest {

	private static final UUID ID = UUID.fromString("3f2c1a9e-7d4b-4e8a-9c1f-2b6d5e8a7c40");

	private static final UUID PARENT_ID = UUID.fromString("8a1b2c3d-4e5f-4a6b-9c7d-0e1f2a3b4c5d");

	private static final ControlRequestDto REQUEST = new ControlRequestDto(
			PARENT_ID, null, "AC-2", "Account Management", "Manage accounts.");

	private static final ControlApiControlRequestDto CALLED_SERVICE_REQUEST = new ControlApiControlRequestDto(
			PARENT_ID, null, "AC-2", "Account Management", "Manage accounts.", "admin-console");

	private static final ControlUpdateRequestDto UPDATE_REQUEST = new ControlUpdateRequestDto(
			null, PARENT_ID, "AC-2(1)", "Automated", null);

	private static final ControlApiControlUpdateRequestDto CALLED_SERVICE_UPDATE_REQUEST = new ControlApiControlUpdateRequestDto(
			null, PARENT_ID, "AC-2(1)", "Automated", null);

	@Mock
	private ControlApiService controlApiService;

	@InjectMocks
	private ControlServiceImpl controlService;

	@Test
	void createControlSendsItWithCreatedByAdminConsoleAndReturnsTheNewId() {
		given(controlApiService.createControl(CALLED_SERVICE_REQUEST)).willReturn(ID);

		assertThat(controlService.createControl(REQUEST)).isEqualTo(ID);
	}

	@Test
	void createControlThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		given(controlApiService.createControl(CALLED_SERVICE_REQUEST)).willThrow(notFound);

		assertThatThrownBy(() -> controlService.createControl(REQUEST)).isSameAs(notFound);
	}

	@Test
	void updateControlSendsEveryField() {
		controlService.updateControl(ID, UPDATE_REQUEST);

		then(controlApiService).should().updateControl(ID, CALLED_SERVICE_UPDATE_REQUEST);
	}

	@Test
	void reviewControlSendsTheReviewWithReviewedByAdminConsole() {
		controlService.reviewControl(ID, new ReviewRequestDto(ReviewStatus.APPROVED, "Checked"));

		then(controlApiService).should()
			.reviewControl(ID, new ControlApiControlReviewRequestDto(UpstreamReviewStatus.APPROVED, "admin-console",
					"Checked"));
	}

	@Test
	void reviewControlThrowsWhatTheCalledServiceThrows() {
		HttpClientErrorException notFound = notFound();
		willThrow(notFound).given(controlApiService).reviewControl(ID,
				new ControlApiControlReviewRequestDto(UpstreamReviewStatus.REJECTED, "admin-console", null));

		assertThatThrownBy(() -> controlService.reviewControl(ID, new ReviewRequestDto(ReviewStatus.REJECTED, null)))
			.isSameAs(notFound);
	}

	private static HttpClientErrorException notFound() {
		return HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, new byte[0], null);
	}

}
