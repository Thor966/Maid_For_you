package com.mfu.Advisor;
import java.nio.file.AccessDeniedException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;


@Controller
@RestControllerAdvice
public class MaidExceptionAdvisor {

	// handle IAE Exception

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> iaeException(IllegalArgumentException iae) {
		return new ResponseEntity<String>(iae.getMessage(), HttpStatus.BAD_REQUEST);
	}

	

    // Handle Number format / Type mismatch
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return new ResponseEntity<>("Invalid parameter type: " + ex.getName(),
                HttpStatus.BAD_REQUEST);
    }

    // Handle validation errors (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
        String errorMsg = ex.getBindingResult()
                            .getFieldErrors()
                            .stream()
                            .map(err -> err.getField() + " : " + err.getDefaultMessage())
                            .findFirst()
                            .orElse("Validation error");

        return new ResponseEntity<>(errorMsg, HttpStatus.BAD_REQUEST);
    }

    // Handle JPA unique constraint / foreign key constraint
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDataIntegrity(DataIntegrityViolationException ex) {
        return new ResponseEntity<>("Database constraint violation: " + ex.getMostSpecificCause().getMessage(),
                HttpStatus.CONFLICT);
    }

    // Handle delete on non-existing ID
    @ExceptionHandler(EmptyResultDataAccessException.class)
    public ResponseEntity<String> handleEmptyResult(EmptyResultDataAccessException ex) {
        return new ResponseEntity<>("Record not found to delete!",
                HttpStatus.NOT_FOUND);
    }

    // Spring Security access denied
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDenied(AccessDeniedException ex) {
        return new ResponseEntity<>("You are not authorized to perform this action!",
                HttpStatus.FORBIDDEN);
    }

    // Handle null pointer exceptions
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<String> handleNPE(NullPointerException ex) {
        return new ResponseEntity<>("Some required data is missing!",
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
	
	
	// Handle all Exception
		@ExceptionHandler(Exception.class)
		public ResponseEntity<String> allException(Exception e) {
			return new ResponseEntity<String>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	

}
