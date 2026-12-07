package com.orinan.api.domain.mail.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.mail.business.MailBusiness;
import com.orinan.api.domain.mail.controller.model.MailResponse;
import com.orinan.api.domain.mail.controller.model.MailSendRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mail")
@RequiredArgsConstructor
public class MailApiController {

    private final MailBusiness mailBusiness;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/send")
    public Api<MailResponse> sendMail(
            @RequestBody @Valid MailSendRequest request
    ){
        var response = mailBusiness.sendMail(request);
        return Api.OK(response);
    }

}
