package com.orinan.api.domain.mail.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.mail.controller.model.MailDto;
import com.orinan.api.domain.mail.controller.model.MailResponse;
import com.orinan.api.domain.mail.controller.model.MailSendRequest;

@Converter
public class MailConverter {

    public MailDto toDto(MailSendRequest request){
        return MailDto.builder()
                .target(request.getTarget())
                .title(request.getTitle())
                .build();
    }

    public MailDto toDto(String title, String html, String target){
        return MailDto.builder()
                .html(html)
                .target(target)
                .title(title)
                .build();
    }

    public MailResponse toResponse(String message, String target){
        return MailResponse.builder()
                .message(message)
                .target(target)
                .build();
    }
}
