package com.orinan.api.domain.naver.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.naver.business.NaverBusiness;
import com.orinan.api.domain.naver.controller.model.NaverRequests;
import com.orinan.api.domain.naver.controller.model.NaverResponses;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/platforms/naver")
@RequiredArgsConstructor
public class NaverApiController {

    private final NaverBusiness business;

    @PutMapping("/connection")
    public Api<PlatformResponses.Connection> connect(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                                       @RequestBody @Valid NaverRequests.Connect request) {
        return Api.OK(business.connect(email, workspaceId, request));
    }

    @DeleteMapping("/connection")
    public Api<Void> disconnect(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        business.disconnect(email, workspaceId);
        return Api.OK(null);
    }

    @GetMapping("/products")
    public Api<NaverResponses.Page<NaverResponses.Product>> products(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @RequestParam(required = false) @Positive Long originNumber,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "25") @Min(1) @Max(100) int size) {
        return Api.OK(business.products(email, workspaceId, originNumber, page, size));
    }

    @GetMapping("/orders")
    public Api<NaverResponses.Page<NaverResponses.Order>> orders(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @RequestParam @DateTimeFormat(iso = DATE) LocalDate date, @RequestParam(required = false) NaverRequests.OrderStatus status,
            @RequestParam(defaultValue = "1") @Min(1) int page, @RequestParam(defaultValue = "25") @Min(1) @Max(100) int size) {
        return Api.OK(business.orders(email, workspaceId, date, status, page, size));
    }

    @GetMapping("/settlements")
    public Api<NaverResponses.Page<NaverResponses.Settlement>> settlements(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @RequestParam @DateTimeFormat(iso = DATE) LocalDate from, @RequestParam @DateTimeFormat(iso = DATE) LocalDate to,
            @RequestParam(defaultValue = "1") @Min(1) int page, @RequestParam(defaultValue = "25") @Min(1) @Max(100) int size) {
        return Api.OK(business.settlements(email, workspaceId, from, to, page, size));
    }

    @GetMapping("/sales")
    public Api<NaverResponses.Page<NaverResponses.Sales>> sales(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @RequestParam @DateTimeFormat(iso = DATE) LocalDate from, @RequestParam @DateTimeFormat(iso = DATE) LocalDate to,
            @RequestParam(defaultValue = "1") @Min(1) int page, @RequestParam(defaultValue = "25") @Min(1) @Max(100) int size) {
        return Api.OK(business.sales(email, workspaceId, from, to, page, size));
    }
}
