package io.github.gracegrc.adminconsoleservice.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ControlMappingUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewStatus;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.ControlHasMappingsException;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.MappingNeedsApprovedContentException;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.RequirementHasMappingsException;
import io.github.gracegrc.adminconsoleservice.service.control.ControlApiService;
import io.github.gracegrc.adminconsoleservice.service.control.ControlMappingApiService;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlApiControlResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingResponseDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingReviewRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.ControlMappingApiMappingUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiRequirementResponseDto;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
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

	@Test
	void reviewMappingApprovesItWhenTheRequirementAndTheControlAreApproved() {
		given(controlMappingApiService.findMappingById(MAPPING_ID)).willReturn(mapping(UpstreamReviewStatus.PENDING));
		given(regulatoryApiService.findRequirementById(REQUIREMENT_ID))
			.willReturn(requirement(UpstreamReviewStatus.APPROVED));
		given(controlApiService.findControlById(CONTROL_ID)).willReturn(control(UpstreamReviewStatus.APPROVED));

		mappingService.reviewMapping(MAPPING_ID, new ReviewRequestDto(ReviewStatus.APPROVED, "Checked"));

		then(controlMappingApiService).should()
			.reviewMapping(MAPPING_ID, new ControlMappingApiMappingReviewRequestDto(UpstreamReviewStatus.APPROVED,
					"admin-console", "Checked"));
	}

	@Test
	void reviewMappingLooksUpTheRequirementAndTheControlInParallelOnTheExecutor() {
		CountDownLatch bothStarted = new CountDownLatch(2);
		Set<Thread> threads = ConcurrentHashMap.newKeySet();
		given(controlMappingApiService.findMappingById(MAPPING_ID)).willReturn(mapping(UpstreamReviewStatus.PENDING));
		given(regulatoryApiService.findRequirementById(REQUIREMENT_ID)).willAnswer(invocation -> {
			awaitTheOther(bothStarted, threads);
			return requirement(UpstreamReviewStatus.APPROVED);
		});
		given(controlApiService.findControlById(CONTROL_ID)).willAnswer(invocation -> {
			awaitTheOther(bothStarted, threads);
			return control(UpstreamReviewStatus.APPROVED);
		});

		mappingService.reviewMapping(MAPPING_ID, new ReviewRequestDto(ReviewStatus.APPROVED, null));

		assertThat(threads).hasSize(2).doesNotContain(Thread.currentThread()).allMatch(Thread::isVirtual);
	}

	@ParameterizedTest
	@CsvSource({ "PENDING, APPROVED", "REJECTED, APPROVED", "APPROVED, PENDING", "APPROVED, REJECTED",
			"UNKNOWN, APPROVED", "APPROVED, UNKNOWN", "PENDING, REJECTED" })
	void reviewMappingRefusesToApproveItUnlessTheRequirementAndTheControlAreApproved(
			UpstreamReviewStatus requirementStatus, UpstreamReviewStatus controlStatus) {
		given(controlMappingApiService.findMappingById(MAPPING_ID)).willReturn(mapping(UpstreamReviewStatus.PENDING));
		given(regulatoryApiService.findRequirementById(REQUIREMENT_ID)).willReturn(requirement(requirementStatus));
		given(controlApiService.findControlById(CONTROL_ID)).willReturn(control(controlStatus));

		assertThatThrownBy(
				() -> mappingService.reviewMapping(MAPPING_ID, new ReviewRequestDto(ReviewStatus.APPROVED, null)))
			.isInstanceOf(MappingNeedsApprovedContentException.class)
			.hasMessage("Mapping " + MAPPING_ID + " needs an approved requirement and control. Approve them first.");
		then(controlMappingApiService).should(never()).reviewMapping(any(), any());
	}

	@ParameterizedTest
	@EnumSource(value = ReviewStatus.class, names = { "REJECTED", "PENDING" })
	void reviewMappingRejectsOrReopensItWithoutLookingUpAnything(ReviewStatus status) {
		mappingService.reviewMapping(MAPPING_ID, new ReviewRequestDto(status, "Why"));

		then(controlMappingApiService).should()
			.reviewMapping(MAPPING_ID, new ControlMappingApiMappingReviewRequestDto(
					UpstreamReviewStatus.valueOf(status.name()), "admin-console", "Why"));
		then(controlMappingApiService).shouldHaveNoMoreInteractions();
		then(regulatoryApiService).shouldHaveNoInteractions();
		then(controlApiService).shouldHaveNoInteractions();
	}

	@Test
	void reviewMappingWithAnUnknownIdThrowsTheNotFoundAndLooksUpNothingElse() {
		HttpClientErrorException notFound = notFound("Control mapping " + MAPPING_ID + " not found");
		given(controlMappingApiService.findMappingById(MAPPING_ID)).willThrow(notFound);

		assertThatThrownBy(
				() -> mappingService.reviewMapping(MAPPING_ID, new ReviewRequestDto(ReviewStatus.APPROVED, null)))
			.isSameAs(notFound);
		then(regulatoryApiService).shouldHaveNoInteractions();
		then(controlApiService).shouldHaveNoInteractions();
	}

	@Test
	void reviewMappingWhenTheRequirementIsGoneThrowsItsNotFoundAndReviewsNothing() {
		HttpClientErrorException notFound = notFound("Requirement " + REQUIREMENT_ID + " not found");
		given(controlMappingApiService.findMappingById(MAPPING_ID)).willReturn(mapping(UpstreamReviewStatus.PENDING));
		given(regulatoryApiService.findRequirementById(REQUIREMENT_ID)).willThrow(notFound);
		lenient().when(controlApiService.findControlById(CONTROL_ID)).thenReturn(control(UpstreamReviewStatus.APPROVED));

		assertThatThrownBy(
				() -> mappingService.reviewMapping(MAPPING_ID, new ReviewRequestDto(ReviewStatus.APPROVED, null)))
			.isInstanceOf(CompletionException.class)
			.cause()
			.isSameAs(notFound);
		then(controlMappingApiService).should(never()).reviewMapping(any(), any());
	}

	@Test
	void reviewMappingThrowsWhatTheControlMappingApiThrows() {
		HttpClientErrorException conflict = HttpClientErrorException.create(HttpStatus.CONFLICT, "Conflict", null,
				new byte[0], null);
		willThrow(conflict).given(controlMappingApiService).reviewMapping(any(), any());

		assertThatThrownBy(
				() -> mappingService.reviewMapping(MAPPING_ID, new ReviewRequestDto(ReviewStatus.REJECTED, null)))
			.isSameAs(conflict);
	}

	private static ControlMappingApiMappingResponseDto mapping(UpstreamReviewStatus status) {
		return new ControlMappingApiMappingResponseDto(MAPPING_ID, REQUIREMENT_ID, CONTROL_ID, "Covers it",
				Instant.parse("2026-10-01T10:15:30Z"), "admin-console", status, null, null, null);
	}

	private static RegulatoryApiRequirementResponseDto requirement(UpstreamReviewStatus status) {
		return new RegulatoryApiRequirementResponseDto(REQUIREMENT_ID, UUID.randomUUID(), null, "Art. 5", null, null,
				Instant.parse("2026-10-01T10:15:30Z"), "admin-console", status, null, null, null);
	}

	private static ControlApiControlResponseDto control(UpstreamReviewStatus status) {
		return new ControlApiControlResponseDto(CONTROL_ID, null, null, "AC-2", "Account Management", null,
				Instant.parse("2026-10-01T10:15:30Z"), "admin-console", status, null, null, null);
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
