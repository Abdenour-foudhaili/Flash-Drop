package produitservice.produitservice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException exception) {
		Map<String, String> fieldErrors = exception.getBindingResult()
				.getFieldErrors()
				.stream()
				.collect(Collectors.toMap(
						error -> error.getField(),
						error -> error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage(),
						(first, second) -> first,
						LinkedHashMap::new));

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", HttpStatus.BAD_REQUEST.value());
		body.put("error", "Validation failed");
		body.put("fieldErrors", fieldErrors);
		return ResponseEntity.badRequest().body(body);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException exception) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", HttpStatus.BAD_REQUEST.value());
		body.put("error", "Validation failed");
		body.put("message", exception.getMessage());
		return ResponseEntity.badRequest().body(body);
	}

	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<Map<String, Object>> handleDataAccess(DataAccessException exception) {
		String rootMessage = null;
		if (exception.getMostSpecificCause() != null) {
			rootMessage = exception.getMostSpecificCause().getMessage();
		}
		if (rootMessage == null) {
			rootMessage = exception.getMessage();
		}
		String normalized = rootMessage == null ? "" : rootMessage.toLowerCase();

		boolean payloadTooLarge = normalized.contains("max_allowed_packet")
				|| (normalized.contains("packet") && normalized.contains("too large"));

		HttpStatus status = payloadTooLarge ? HttpStatus.PAYLOAD_TOO_LARGE : HttpStatus.INTERNAL_SERVER_ERROR;
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", status.value());
		body.put("error", payloadTooLarge ? "Payload too large" : "Internal server error");
		body.put("message", payloadTooLarge
				? "Product images payload is too large for the current database/server limits. Reduce image size/count, or increase MySQL max_allowed_packet."
				: "A database error occurred while saving the product. Details: " + rootMessage);

		return ResponseEntity.status(status).body(body);
	}
}
