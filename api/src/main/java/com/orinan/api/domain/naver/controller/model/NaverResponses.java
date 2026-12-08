package com.orinan.api.domain.naver.controller.model;

import java.math.BigDecimal;
import java.util.List;

public final class NaverResponses {

    private NaverResponses() {
    }

    public record Page<T>(List<T> rows, boolean hasNext) {
    }

    public record Product(String number, String originNumber, String name, String status, Long salePrice,
                          Long discountedPrice, Integer stock) {
    }

    public record Order(String productOrderId, String orderId, String name, String status, Integer quantity,
                        Long paymentAmount, String orderedAt, String paidAt) {
    }

    public record Settlement(String basisFrom, String basisTo, String expectedDate, String completedDate,
                             BigDecimal paymentSettleAmount, BigDecimal commission, BigDecimal settleAmount) {
    }

    public record Sales(String basisDate, BigDecimal totalAmount, BigDecimal taxableAmount, BigDecimal taxExemptAmount) {
    }
}
