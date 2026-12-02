package com.orinan.api.domain.mail.controller.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MailSendRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String message;

    @NotBlank
    private String target;
}
