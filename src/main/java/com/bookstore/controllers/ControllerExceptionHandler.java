package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.exceptions.ForeignKeyReferenceException;
import com.bookstore.exceptions.NoEntityInListException;
import com.bookstore.models.validation.ConstrainViolation;
import com.bookstore.models.validation.ValidationErrorResponse;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@Slf4j
@RestControllerAdvice("com.bookstore")
public class ControllerExceptionHandler {

  /**
   * This method handles the exceptions thrown in the service layer, when an entity doesn't exist.
   *
   * @param exception A NoSuchElement type exception.
   * @return An error response which contains the exception message.
   */
  @ExceptionHandler(NoSuchElementException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ResponseEntity<ErrorResponse> handleNoSuchElementException(
      NoSuchElementException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(ErrorResponse.create(exception, HttpStatus.NOT_FOUND, exception.getMessage()));
  }

  /**
   * This method handles the validation exceptions regarding the request parameters.
   *
   * @param exception A HandlerMethodValidationException type exception.
   * @return An error response which contains the exception message.
   */
  @ExceptionHandler(HandlerMethodValidationException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<ErrorResponse> handleHandlerMethodValidationException(
      HandlerMethodValidationException exception) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.create(exception, HttpStatus.BAD_REQUEST, exception.getMessage()));
  }

  /**
   * This method handles the custom exception thrown by the service layer, when an entity already
   * exists.
   *
   * @param exception A custom DuplicateEntityException type exception.
   * @return An error response which contains the exception message.
   */
  @ExceptionHandler(DuplicateEntityException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<ErrorResponse> handleDuplicateEntityException(
      DuplicateEntityException exception) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.create(exception, HttpStatus.BAD_REQUEST, exception.getMessage()));
  }

  /**
   * @param exception A MethodArgumentNotValidException type parameter.
   * @return A custom error response object which contains multiple validation errors.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<ValidationErrorResponse> handleMethodArgumentNotValidException(
      MethodArgumentNotValidException exception) {

    List<ConstrainViolation> errors =
        exception.getFieldErrors().stream()
            .map(
                violation ->
                    ConstrainViolation.builder()
                        .message(violation.getDefaultMessage())
                        .fieldName(violation.getField())
                        .rejectedValue(
                            Objects.isNull(violation.getRejectedValue())
                                ? "null"
                                : violation.getRejectedValue().toString())
                        .build())
            .toList();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            ValidationErrorResponse.builder()
                .message(ErrorMessages.VALIDATION_ERROR)
                .errors(errors)
                .build());
  }

  /**
   * This method handles the custom exception thrown by the service layer, when a foreign key is
   * referenced by another entity.
   *
   * @param exception A ForeignKeyReferenceException type exception.
   * @return An error response which contains the exception message.
   */
  @ExceptionHandler(ForeignKeyReferenceException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<ErrorResponse> handleForeignKeyReferenceException(
      ForeignKeyReferenceException exception) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.create(exception, HttpStatus.BAD_REQUEST, exception.getMessage()));
  }

  /**
   * This method handles the custom exception thrown by the service layer, when a list is empty.
   *
   * @param exception A NoEntityInListException type exception.
   * @return An error response which contains the exception message.
   */
  @ExceptionHandler(NoEntityInListException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<ErrorResponse> handleNoEntityInListException(
      NoEntityInListException exception) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.create(exception, HttpStatus.BAD_REQUEST, exception.getMessage()));
  }

  @ExceptionHandler(AuthorizationDeniedException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public ResponseEntity<ErrorResponse> handleAuthorizationDeniedException(
          NoEntityInListException exception)
  {
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ErrorResponse.create(exception, HttpStatus.FORBIDDEN, exception.getMessage()));
  }

  /**
   * A method that handles all the exceptions thrown by the system, that are not handle by the rest
   * of the methods.
   *
   * @param exception A general Exception type exception.
   * @return An error response which contains the exception message.
   */
  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ResponseEntity<ErrorResponse> handleAllExceptions(Exception exception) {
    log.error(exception.getMessage(), exception.fillInStackTrace());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
            ErrorResponse.create(
                exception, HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessages.GENERIC_ERROR_MESSAGE));
  }
}
