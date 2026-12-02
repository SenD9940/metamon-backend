package com.orinan.api.exceptionhandler;

import com.orinan.api.common.api.Api;
import java.util.stream.Collectors;

import com.orinan.api.common.code.ApiCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ValidExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Api<Object>> handleValidation(
            MethodArgumentNotValidException exception
    ) {
        String description = exception.getBindingResult()
                .getAllErrors()
                .stream()
                .map(ValidExceptionHandler::formatError)
                .distinct()
                .collect(Collectors.joining(", "));

        return ResponseEntity.badRequest()
                .body(Api.ERROR(ApiCode.BAD_REQUEST, description));
    }

    private static String formatError(ObjectError error) {
        String message = error.getDefaultMessage();
        if (message == null || message.isBlank()) {
            message = "입력값이 올바르지 않습니다.";
        }

        if (error instanceof FieldError fieldError) {
            return fieldError.getField() + ": " + message;
        }

        return message;
    }
}