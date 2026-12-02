package com.orinan.api.domain.mail.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.domain.mail.controller.model.MailResponse;
import com.orinan.api.domain.mail.controller.model.MailSendRequest;
import com.orinan.api.domain.mail.converter.MailConverter;
import com.orinan.api.domain.mail.sender.SmtpMailSender;
import com.orinan.api.domain.mail.template.MailTemplate;
import lombok.RequiredArgsConstructor;

@Business
@RequiredArgsConstructor
public class MailBusiness {

    private final SmtpMailSender smtpMailSender;
    private final MailConverter mailConverter;

    public MailResponse sendMail(MailSendRequest request){
        String html = MailTemplate.simpleText(request.getMessage());
        var mailDto = mailConverter.toDto(request);
        mailDto.setHtml(html);
        var result = smtpMailSender.sendHtml(mailDto);
        return mailConverter.toResponse(result, request.getTarget());
    }
}
