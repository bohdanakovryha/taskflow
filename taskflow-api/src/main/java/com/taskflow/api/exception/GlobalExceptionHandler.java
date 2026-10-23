package com.taskflow.api.exception;

import com.taskflow.core.exception.CyclicDependencyException;
import com.taskflow.core.exception.InvalidTaskStateException;
import com.taskflow.core.exception.TaskValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

// Turns exceptions into HTTP responses in one format: Problem Details (RFC 9457).
// The parent class already handles standard Spring MVC errors (malformed JSON, wrong parameter type,
// unknown URL, wrong HTTP method). This class adds the field list for validation errors
// and maps the application's own exceptions.
//
// Example response body:
// {
//   "type": "about:blank",
//   "title": "Validation failed",
//   "status": 400,
//   "detail": "Request has 2 invalid field(s)",
//   "instance": "/api/tasks",
//   "errors": { "title": "must not be blank", "skillId": "must not be null" }
// }
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 400: a request body annotated with @Valid breaks a validation rule.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                   HttpHeaders headers,
                                                                   HttpStatusCode status,
                                                                   WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (var error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        ProblemDetail problem = ex.getBody();
        problem.setTitle("Validation failed");
        problem.setDetail("Request has " + errors.size() + " invalid field(s)");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // 400: a business rule from taskflow-core is broken, e.g. a blank tag name.
    @ExceptionHandler(TaskValidationException.class)
    public ProblemDetail handleTaskValidation(TaskValidationException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Validation failed", ex.getMessage());
    }

    // 404: the requested resource does not exist.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Resource not found", ex.getMessage());
    }

    // 409: the request conflicts with the current state, e.g. a duplicate name or a forbidden status change.
    @ExceptionHandler({ConflictException.class, InvalidTaskStateException.class, CyclicDependencyException.class})
    public ProblemDetail handleConflict(RuntimeException ex) {
        return problem(HttpStatus.CONFLICT, "Conflict", ex.getMessage());
    }

    // 409: the database rejected the change (unique or foreign key constraint).
    // The SQL details are logged but not sent to the client.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Conflict", "The change violates a data integrity rule");
    }

    // 409: somebody else changed the same task at the same time (@Version check failed).
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
        return problem(HttpStatus.CONFLICT, "Conflict", "The resource was modified by another request, try again");
    }

    // 500: anything unexpected. The client gets a generic message; the stack trace goes to the log.
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error", "Something went wrong on the server");
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
