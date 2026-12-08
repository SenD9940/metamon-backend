package com.orinan.api.domain.naver.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.naver.controller.model.NaverResponses;
import com.orinan.api.external.naver.model.NaverCommerceModels.*;

import java.util.List;
import java.util.function.Function;

@Converter
public class NaverConverter {

    public NaverResponses.Page<NaverResponses.Product> toProducts(ProductPage source, int page) {
        var rows = list(source.contents()).stream().flatMap(group -> list(group.channelProducts()).stream())
                .filter(product -> "STOREFARM".equals(product.channelServiceType()))
                .map(product -> new NaverResponses.Product(product.channelProductNo(), product.originProductNo(), product.name(),
                        product.statusType(), product.salePrice(), product.discountedPrice(), product.stockQuantity()))
                .toList();
        return new NaverResponses.Page<>(rows, source.totalPages() != null && page < source.totalPages());
    }

    public NaverResponses.Page<NaverResponses.Order> toOrders(OrderPage source, int page) {
        return toPage(source.contents(), source.pagination(), page, row -> {
            var content = row.content();
            var order = content == null ? null : content.order();
            var product = content == null ? null : content.productOrder();
            return new NaverResponses.Order(row.productOrderId(), order == null ? null : order.orderId(),
                    product == null ? null : product.productName(), product == null ? null : product.productOrderStatus(),
                    product == null ? null : product.quantity(), product == null ? null : product.totalPaymentAmount(),
                    order == null ? null : order.orderDate(), order == null ? null : order.paymentDate());
        });
    }

    public NaverResponses.Page<NaverResponses.Settlement> toSettlements(SettlementPage source, int page) {
        return toPage(source.elements(), source.pagination(), page, row -> new NaverResponses.Settlement(row.settleBasisStartDate(),
                row.settleBasisEndDate(), row.settleExpectDate(), row.settleCompleteDate(), row.paySettleAmount(),
                row.commissionSettleAmount(), row.settleAmount()));
    }

    public NaverResponses.Page<NaverResponses.Sales> toSales(SalesPage source, int page) {
        return toPage(source.elements(), source.pagination(), page, row -> new NaverResponses.Sales(row.settleBasisDate(),
                row.totalSalesAmount(), row.taxationSalesAmount(), row.taxExemptionSalesAmount()));
    }

    private <T, R> NaverResponses.Page<R> toPage(List<T> rows, Pagination pagination, int page, Function<T, R> map) {
        boolean next = pagination != null && (Boolean.TRUE.equals(pagination.hasNext())
                || (pagination.totalPages() != null && page < pagination.totalPages()));
        return new NaverResponses.Page<>(list(rows).stream().map(map).toList(), next);
    }

    private <T> List<T> list(List<T> rows) {
        return rows == null ? List.of() : rows;
    }
}
