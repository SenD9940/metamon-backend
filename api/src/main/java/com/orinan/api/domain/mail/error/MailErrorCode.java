package com.orinan.api.domain.mail.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum MailErrorCode implements CodeIfs {

    MAIL_SEND_ERROR(HttpStatus.INTERNAL_SERVER_ERROR.value(), 2500, "메일 발송중 에러가 발생하였습니다"),

    ;

    private final Integer httpStatusCode;

    private final Integer code;

    private final String description;
}
