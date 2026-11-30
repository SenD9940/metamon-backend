package com.orinan.api.domain.user.controller.v1.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterRequest {

    // 비어 있거나 이메일 형식에 맞지 않는 입력은 400으로 처리합니다.
    @NotBlank(message = "이메일을 입력해 주세요.")
    @Email(message = "올바른 이메일 형식을 입력해 주세요.")
    @Size(max = 254, message = "이메일은 254자 이하여야 합니다.")
    private String email;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    @Size(min = 8, max = 72, message = "비밀번호는 8자 이상, 72자 이하여야 합니다.")
    @ToString.Exclude
    private String password;

    // 기존 first_name과 Swagger가 안내하는 firstName을 모두 받습니다.
    @JsonAlias("firstName")
    @NotBlank(message = "이름을 입력해 주세요.")
    @Size(max = 100, message = "이름은 100자 이하여야 합니다.")
    private String name;

    @JsonAlias("emailVerificationCode")
    @NotBlank(message = "이메일 인증번호를 입력해 주세요.")
    @Pattern(regexp = "[0-9]{6}", message = "이메일 인증번호 6자리를 입력해 주세요.")
    @ToString.Exclude
    private String emailVerificationCode;
}
