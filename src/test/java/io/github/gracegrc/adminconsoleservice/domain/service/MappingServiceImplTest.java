package io.github.gracegrc.adminconsoleservice.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.ControlHasMappingsException;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.RequirementHasMappingsException;
import io.github.gracegrc.adminconsoleservice.service.control.ControlApiService;
import io.github.gracegrc.adminconsoleservice.service.control.ControlMappingApiService;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryApiService;
import io.github.gracegrc.adminconsoleservice.service.regulatory.RegulatoryIngestionService;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@ExtendWith(MockitoExtension.class)
class MappingServiceImplTest {

	private static final UUID REQUIREMENT_ID = UUID.fromString("5d6e7f80-1a2b-4c3d-8e4f-5a6b7c8d9e0f");

	private static final UUID CONTROL_ID = UUID.fromString("80910213-4d5e-4f60-b172-8d9e0f1a2b3c");

	private static final UUID MAPPING_ID = UUID.fromString("7f809102-3c4d-4e5f-a061-7c8d9e0f1a2b");

	private static final ControlMappingRequestDto REQUEST = new ControlMappingRequestDto(REQUIREMENT_ID, CONTROL_ID,
			"Covers it");

	private static final ControlMappingApiMappingRequestDto API_REQUEST = new ControlMappingApiMappingRequestDto(
			REQUIREMENT_ID, CONTROL_ID, "Covers it", "admin-console");

	private static final List<ControlMappingApiMappingResponseDto> MAPPINGS = List
		.of(new ControlMappingApiMappingResponseDto(MAPPING_ID, REQUIREMENT_ID, CONTROL_ID, "Covers it",
				Instant.parse("2026-10-01T10:15:30Z"), "admin-console",
				UpstreamReviewStatus.APPROVED, null, null, null));

	@Mock
	private RegulatoryApiService regulatoryApiService;

	@Mock
	private RegulatoryIngestionService regulatoryIngestionService;

	@Mock
	private ControlApiService controlApiService;

	@Mock
	private ControlMappingApiService controlMappingApiService;

	private ExecutorService executor;

	private MappingServiceImpl mappingService;

	@BeforeEach
	void createService() {
		executor = Executors.newVirtualThreadPerTaskExecutor();
		mappingService = new MappingServiceImpl(regulatoryApiService, regulatoryIngestionService, controlApiService,
				controlMappingApiService, executor);
	}

	@AfterEach
	void closeExecutor() {
		executor.close();
	}

	@Test
	void createMappingLooksUpTheRequirementAndTheControlThenCreatesIt() {
		given(controlMappingApiService.createMapping(API_REQUEST)).willReturn(MAPPING_ID);

		assertThat(mappingService.createMapping(REQUEST)).isEqualTo(MAPPING_ID);
		then(regulatoryApiService).should().findRequirementById(REQUIREMENT_ID);
		then(controlApiService).should().findControlById(CONTROL_ID);
	}

	@Test
	void createMappingRunsBothLookupsInParallelOnTheExecutor() {
		CountDownLatch bothStarted = new CountDownLatch(2);
		Set<Thread> threads = ConcurrentHashMap.newKeySet();
		given(regulatoryApiService.findRequirementById(REQUIREMENT_ID))
			.willAnswer(invocation -> awaitTheOther(bothStarted, threads));
		given(controlApiService.findControlById(CONTROL_ID)).willAnswer(invocation -> awaitTheOther(bothStarted, threads));
		given(controlMappingApiService.createMapping(API_REQUEST)).willReturn(MAPPING_ID);

		assertThat(mappingService.createMapping(REQUEST)).isEqualTo(MAPPING_ID);
		assertThat(threads).hasSize(2).doesNotContain(Thread.currentThread()).allMatch(Thread::isVirtual);
	}

	@Test
	void createMappingForAnUnknownRequirementThrowsTheNotFoundAndCreatesNothing() {
		HttpClientErrorException notFound = notFound("Requirement " + REQUIREMENT_ID + " not found");
		given(regulatoryApiService.findRequirementById(REQUIREMENT_ID)).willThrow(notFound);

		assertThatThrownBy(() -> mappingService.createMapping(REQUEST)).isInstanceOf(CompletionException.class)
			.cause()
			.isSameAs(notFound);
		then(controlMappingApiService).shouldHaveNoInteractions();
	}

	@Test
	void createMappingForAnUnknownControlThrowsTheNotFoundAndCreatesNothing() {
		HttpClientErrorException notFound = notFound("Control " + CONTROL_ID + " not found");
		given(controlApiService.findControlById(CONTROL_ID)).willThrow(notFound);

		assertThatThrownBy(() -> mappingService.createMapping(REQUEST)).isInstanceOf(CompletionException.class)
			.cause()
			.isSameAs(notFound);
		then(controlMappingApiService).shouldHaveNoInteractions();
	}

	@Test
	void createMappingWhenALookupFailsThrowsItAndCreatesNothing() {
		RestClientException unavailable = new RestClientException("The regulatory API is unavailable");
		given(regulatoryApiService.findRequirementById(REQUIREMENT_ID)).willThrow(unavailable);

		assertThatThrownBy(() -> mappingService.createMapping(REQUEST)).isInstanceOf(CompletionException.class)
			.cause()
			.isSameAs(unavailable);
		then(controlMappingApiService).shouldHaveNoInteractions();
	}

	@Test
	void updateMappingSendsTheRationaleToTheControlMappingApi() {
		mappingService.updateMapping(MAPPING_ID, new ControlMappingUpdateRequestDto("Covers it in full"));

		then(controlMappingApiService).should()
			.updateMapping(MAPPING_ID, new ControlMappingApiMappingUpdateRequestDto("Covers it in full"));
	}

	@Test
	void updateMappingWithAnUnknownIdThrowsTheNotFound() {
		HttpClientErrorException notFound = notFound("Mapping " + MAPPING_ID + " not found");
		willThrow(notFound).given(controlMappingApiService)
			.updateMapping(MAPPING_ID, new ControlMappingApiMappingUpdateRequestDto(null));

		assertThatThrownBy(() -> mappingService.updateMapping(MAPPING_ID, new ControlMappingUpdateRequestDto(null)))
			.isSameAs(notFound);
	}

	@Test
	void deleteMappingDeletesItThroughTheControlMappingApi() {
		mappingService.deleteMapping(MAPPING_ID);

		then(controlMappingApiService).should().deleteMapping(MAPPING_ID);
		then(regulatoryApiService).shouldHaveNoInteractions();
		then(controlApiService).shouldHaveNoInteractions();
	}

	@Test
	void deleteRequirementWithoutMappingsDeletesItThroughTheIngestionService() {
		given(controlMappingApiService.findMappingsByRequirementId(REQUIREMENT_ID)).willReturn(List.of());

		mappingService.deleteRequirement(REQUIREMENT_ID);

		then(regulatoryIngestionService).should().deleteRequirement(REQUIREMENT_ID);
	}

	@Test
	void deleteRequirementWithMappingsThrowsHasMappingsAndDeletesNothing() {
		given(controlMappingApiService.findMappingsByRequirementId(REQUIREMENT_ID)).willReturn(MAPPINGS);

		assertThatThrownBy(() -> mappingService.deleteRequirement(REQUIREMENT_ID))
			.isInstanceOf(RequirementHasMappingsException.class)
			.hasMessage("Requirement " + REQUIREMENT_ID + " has mappings. Remove them first.");
		then(regulatoryIngestionService).shouldHaveNoInteractions();
		then(controlApiService).shouldHaveNoInteractions();
	}

	@Test
	void deleteRequirementWhenTheMappingLookupFailsThrowsItAndDeletesNothing() {
		RestClientException unavailable = new RestClientException("The control mapping API is unavailable");
		given(controlMappingApiService.findMappingsByRequirementId(REQUIREMENT_ID)).willThrow(unavailable);

		assertThatThrownBy(() -> mappingService.deleteRequirement(REQUIREMENT_ID)).isSameAs(unavailable);
		then(regulatoryIngestionService).shouldHaveNoInteractions();
	}

	@Test
	void deleteControlWithoutMappingsDeletesItThroughTheControlApi() {
		given(controlMappingApiService.findMappingsByControlId(CONTROL_ID)).willReturn(List.of());

		mappingService.deleteControl(CONTROL_ID);

		then(controlApiService).should().deleteControl(CONTROL_ID);
	}

	@Test
	void deleteControlWithMappingsThrowsHasMappingsAndDeletesNothing() {
		given(controlMappingApiService.findMappingsByControlId(CONTROL_ID)).willReturn(MAPPINGS);

		assertThatThrownBy(() -> mappingService.deleteControl(CONTROL_ID))
			.isInstanceOf(ControlHasMappingsException.class)
			.hasMessage("Control " + CONTROL_ID + " has mappings. Remove them first.");
		then(controlApiService).shouldHaveNoInteractions();
		then(regulatoryIngestionService).shouldHaveNoInteractions();
	}

	@Test
	void deleteControlWhenTheMappingLookupFailsThrowsItAndDeletesNothing() {
		RestClientException unavailable = new RestClientException("The control mapping API returned 500");
		given(controlMappingApiService.findMappingsByControlId(CONTROL_ID)).willThrow(unavailable);

		assertThatThrownBy(() -> mappingService.deleteControl(CONTROL_ID)).isSameAs(unavailable);
		then(controlApiService).shouldHaveNoInteractions();
	}

	@Test
	void deleteControlWithAnUnknownIdThrowsTheNotFound() {
		HttpClientErrorException notFound = notFound("Control " + CONTROL_ID + " not found");
		given(controlMappingApiService.findMappingsByControlId(CONTROL_ID)).willReturn(List.of());
		willThrow(notFound).given(controlApiService).deleteControl(CONTROL_ID);

		assertThatThrownBy(() -> mappingService.deleteControl(CONTROL_ID)).isSameAs(notFound);
	}

	private static Object awaitTheOther(CountDownLatch bothStarted, Set<Thread> threads) throws InterruptedException {
		threads.add(Thread.currentThread());
		bothStarted.countDown();
		assertThat(bothStarted.await(5, TimeUnit.SECONDS)).as("the other lookup started").isTrue();
		return null;
	}

	private static HttpClientErrorException notFound(String detail) {
		return HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null,
				("{\"status\":404,\"detail\":\"" + detail + "\"}").getBytes(StandardCharsets.UTF_8),
				StandardCharsets.UTF_8);
	}

}
