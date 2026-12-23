package edu.sst.campusequipmentlending.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import edu.sst.campusequipmentlending.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorResponse> error(int status, String message, HttpServletRequest request,
                                               Map<String, String> details) {
        return ResponseEntity.status(status).body(
                new ErrorResponse(status, message, request.getRequestURI(), details));
    }

    @ExceptionHandler(LendingDeskProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleLendingDeskProfileNotFound(
            LendingDeskProfileNotFoundException ex, HttpServletRequest request) {
        return error(404, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(EquipmentItemNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEquipmentItemNotFound(
            EquipmentItemNotFoundException ex, HttpServletRequest request) {
        return error(404, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DuplicateLendingDeskProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateLendingDeskProfileEmail(
            DuplicateLendingDeskProfileEmailException ex, HttpServletRequest request) {
        return error(409, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex,
                                                               HttpServletRequest request) {
        return error(400, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex,
                                                               HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(field ->
                errors.putIfAbsent(field.getField(), field.getDefaultMessage()));
        return error(400, "Request validation failed", request, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleParameterValidation(ConstraintViolationException ex,
                                                                    HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(v -> {
            String path = v.getPropertyPath().toString();
            errors.putIfAbsent(path.substring(path.lastIndexOf('.') + 1), v.getMessage());
        });
        return error(400, "Invalid request parameters", request, errors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            errors.put(mismatch.getName(), "Invalid parameter type");
        } else if (ex instanceof MissingServletRequestParameterException missing) {
            errors.put(missing.getParameterName(), "Required parameter is missing");
        } else if (ex.getCause() instanceof JsonMappingException json && !json.getPath().isEmpty()) {
            String field = json.getPath().get(0).getFieldName();
            if (field != null) errors.put(field, "Invalid or null value");
        }
        return error(400, "Malformed request", request, errors);
    }

    @ExceptionHandler({org.springframework.web.HttpRequestMethodNotSupportedException.class,
            org.springframework.web.HttpMediaTypeNotSupportedException.class,
            org.springframework.web.HttpMediaTypeNotAcceptableException.class,
            org.springframework.web.servlet.resource.NoResourceFoundException.class,
            org.springframework.web.servlet.NoHandlerFoundException.class,
            ResponseStatusException.class})
    public ResponseEntity<ErrorResponse> handleFramework(Exception ex, HttpServletRequest request) {
        return framework((org.springframework.web.ErrorResponse) ex, request);
    }

    private ResponseEntity<ErrorResponse> framework(org.springframework.web.ErrorResponse ex,
                                                     HttpServletRequest request) {
        int status = ex.getStatusCode().value();
        HttpStatus known = HttpStatus.resolve(status);
        String message = known == null ? "HTTP error" : known.getReasonPhrase();
        return ResponseEntity.status(status).headers(ex.getHeaders())
                .body(new ErrorResponse(status, message, request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(Exception ex, HttpServletRequest request) {
        if (ex instanceof org.springframework.web.ErrorResponse http) return framework(http, request);
        log.error("Unexpected failure at {}", request.getRequestURI(), ex);
        return error(500, "Internal server error", request, Map.of());
    }
}
