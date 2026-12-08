package com.orinan.api.external.naver.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public final class NaverCommerceModels {

    private NaverCommerceModels() {
    }

    public record Credentials(String clientId, String clientSecret) {
        @Override
        public String toString() {
            return "Naver Commerce credentials";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Token(@JsonProperty("access_token") String accessToken, @JsonProperty("expires_in") Long expiresIn) {
        @Override
        public String toString() {
            return "Naver Commerce token";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ProductPage(List<ProductGroup> contents, Integer totalPages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ProductGroup(List<Product> channelProducts) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Product(String channelProductNo, String originProductNo, String channelServiceType, String name,
                          String statusType, Long salePrice, Long discountedPrice, Integer stockQuantity) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrderResponse(OrderPage data) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrderPage(List<OrderRow> contents, Pagination pagination) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrderRow(String productOrderId, OrderContent content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OrderContent(Order order, ProductOrder productOrder) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Order(String orderId, String orderDate, String paymentDate) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ProductOrder(String productName, String productOrderStatus, Integer quantity, Long totalPaymentAmount) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Pagination(Boolean hasNext, Integer totalPages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SettlementPage(List<Settlement> elements, Pagination pagination) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Settlement(String settleBasisStartDate, String settleBasisEndDate, String settleExpectDate,
                             String settleCompleteDate, BigDecimal paySettleAmount, BigDecimal commissionSettleAmount,
                             BigDecimal settleAmount) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SalesPage(List<Sales> elements, Pagination pagination) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Sales(String settleBasisDate, BigDecimal totalSalesAmount, BigDecimal taxationSalesAmount,
                        BigDecimal taxExemptionSalesAmount) {
    }
}
