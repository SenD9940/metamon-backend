package com.orinan.api.exceptionhandler;

import com.orinan.api.common.api.Api;
import com.orinan.api.common.code.CodeIfs;
import com.orinan.api.common.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Api<Object>> handleApiException(ApiException exception) {
        CodeIfs code = exception.getCodeIfs();
        int httpStatus = code.getHttpStatusCode();

        if (httpStatus >= 500) {
            log.error("API request failed with HTTP status " + httpStatus, exception);
        }

        return ResponseEntity.status(httpStatus)
                .body(Api.ERROR(code, exception.getDescription()));
    }
}
