package com.api.app.controller.claim;

import com.api.app.common.dto.ApiResponse;
import com.api.app.dto.request.claim.OrderCancelRequest;
import com.api.app.dto.response.claim.OrderCancelResponse;
import com.api.app.dto.response.claim.OrderDetailResponse;
import com.api.app.dto.response.claim.OrderListResponse;
import com.api.app.service.claim.ClaimApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 클레임 Controller
 * API 요청/응답 처리 및 검증만 담당합니다.
 * 회원 정보는 SecurityUtil에서 조회하므로 파라미터로 받지 않습니다.
 */
@RestController
@RequestMapping("/api/claim")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "클레임 관리", description = "주문상세 조회 및 주문취소 API")
public class ClaimController {

    private final ClaimApplicationService claimApplicationService;

    @Operation(summary = "주문 목록 조회", description = "회원의 전체 주문 목록을 조회합니다")
    @GetMapping("/orders")
    public ApiResponse<List<OrderListResponse>> getOrderList() {
        log.info("주문 목록 조회 API 호출");
        List<OrderListResponse> response = claimApplicationService.getOrderList();
        return ApiResponse.success(response);
    }

    @Operation(summary = "주문상세 조회", description = "주문번호로 주문 상세 정보를 조회합니다 (PRD 2.5.1)")
    @Parameter(name = "ordNo", description = "주문번호", required = true, example = "20251108O000001")
    @GetMapping("/orders/{ordNo}")
    public ApiResponse<OrderDetailResponse> getOrderDetail(
            @PathVariable String ordNo
    ) {
        log.info("주문상세 조회 API 호출: ordNo={}", ordNo);
        OrderDetailResponse response = claimApplicationService.getOrderDetail(ordNo);
        return ApiResponse.success(response);
    }

    @Operation(summary = "주문취소", description = "선택한 상품을 취소하고 환불 처리합니다 (PRD 2.5.3)")
    @PostMapping("/orders/cancel")
    public ApiResponse<OrderCancelResponse> cancelOrder(
            @Validated @RequestBody OrderCancelRequest request
    ) {
        log.info("주문취소 API 호출: ordNo={}, cancelProducts={}",
            request.getOrdNo(), request.getCancelProducts().size());

        OrderCancelResponse response = claimApplicationService.cancelOrder(request);
        return ApiResponse.success(response);
    }
}
