package com.orinan.api.external.mail.sender;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.mail.controller.model.MailDto;
import com.orinan.api.domain.mail.error.MailErrorCode;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SmtpMailSender {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String from;

    public String sendHtml(MailDto dto) {
        var message = javaMailSender.createMimeMessage();
        var helper = new MimeMessageHelper(message, "UTF-8");

        try{
            helper.setFrom(from);
            helper.setTo(dto.getTarget());
            helper.setSubject(dto.getTitle());
            helper.setText(dto.getHtml(), true); // true면 text/html로 발송
        }catch (MessagingException exception){
            throw new ApiException(MailErrorCode.MAIL_SEND_ERROR);
        }

        javaMailSender.send(message);

        return "메일 발송 완료";
    }

}
