package io.github.gracegrc.adminconsoleservice.domain.controller;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.ControlHasMappingsException;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.MappingNeedsApprovedContentException;
import io.github.gracegrc.adminconsoleservice.domain.model.exception.RequirementHasMappingsException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.databind.exc.InvalidFormatException;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private final DataSize maxFileSize;

	public ApiExceptionHandler(@Value("${admin-console.max-file-size}") DataSize maxFileSize) {
		this.maxFileSize = maxFileSize;
	}

	@ExceptionHandler({ RequirementHasMappingsException.class, ControlHasMappingsException.class,
			MappingNeedsApprovedContentException.class })
	public ProblemDetail handleConflict(RuntimeException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler(RestClientResponseException.class)
	public ResponseEntity<Object> handleIngestionServiceResponse(RestClientResponseException ex) {
		if (!ex.getStatusCode().is4xxClientError()) {
			return badGateway("The regulatory ingestion service returned " + ex.getStatusCode().value());
		}
		HttpHeaders headers = new HttpHeaders();
		MediaType contentType = ex.getResponseHeaders() != null ? ex.getResponseHeaders().getContentType() : null;
		if (contentType != null) {
			headers.setContentType(contentType);
		}
		return new ResponseEntity<>(ex.getResponseBodyAsByteArray(), headers, ex.getStatusCode());
	}

	@ExceptionHandler(ResourceAccessException.class)
	public ResponseEntity<Object> handleIngestionServiceUnavailable(ResourceAccessException ex) {
		return badGateway("The regulatory ingestion service is unavailable");
	}

	@ExceptionHandler(RestClientException.class)
	public ResponseEntity<Object> handleIngestionServiceInvalidResponse(RestClientException ex) {
		return badGateway(ex.getMessage());
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail problem = ex.getBody();
		Map<String, String> errors = ex.getBindingResult()
			.getFieldErrors()
			.stream()
			.collect(Collectors.toMap(FieldError::getField, error -> String.valueOf(error.getDefaultMessage()),
					(first, second) -> first));
		problem.setProperty("errors", errors);
		return handleExceptionInternal(ex, problem, headers, status, request);
	}

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ResponseEntity<Object> response = super.handleHttpMessageNotReadable(ex, headers, status, request);
		if (ex.getCause() instanceof InvalidFormatException invalid && invalid.getTargetType() != null
				&& invalid.getTargetType().isEnum() && !invalid.getPath().isEmpty() && response != null
				&& response.getBody() instanceof ProblemDetail problem) {
			problem.setProperty("errors", Map.of(invalid.getPath().getLast().getPropertyName(),
					"must be one of " + knownValues(invalid.getTargetType())));
		}
		return response;
	}

	@Override
	protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status,
				"The file is larger than " + maxFileSize.toMegabytes() + " MB.");
		return handleExceptionInternal(ex, problem, headers, status, request);
	}

	private static String knownValues(Class<?> type) {
		return Arrays.stream(type.getFields())
			.filter(Field::isEnumConstant)
			.filter(constant -> !constant.isAnnotationPresent(JsonEnumDefaultValue.class))
			.map(Field::getName)
			.collect(Collectors.joining(", "));
	}

	private ResponseEntity<Object> badGateway(String detail) {
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
			.body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, detail));
	}

}
