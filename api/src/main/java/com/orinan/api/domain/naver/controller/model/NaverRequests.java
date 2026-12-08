package com.orinan.api.domain.naver.controller.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class NaverRequests {

    private NaverRequests() {
    }

    public record Connect(@NotBlank @Size(max = 100) String account,
                          @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String clientId,
                          @NotBlank @Pattern(regexp = "[$]2[aby][$](0[4-9]|1[0-2])[$][./A-Za-z0-9]{22}([./A-Za-z0-9]{31})?",
                                  message = "커머스API센터에서 발급한 애플리케이션 시크릿을 입력해 주세요.") String clientSecret) {
        @Override
        public String toString() {
            return "Naver Commerce connection request";
        }
    }

    public enum OrderStatus {
        PAYMENT_WAITING, PAYED, DELIVERING, DELIVERED, PURCHASE_DECIDED, EXCHANGED, CANCELED, RETURNED, CANCELED_BY_NOPAYMENT
    }
}
