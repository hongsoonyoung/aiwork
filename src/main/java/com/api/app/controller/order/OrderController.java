package com.api.app.controller.order;

import com.api.app.common.dto.ApiResponse;
import com.api.app.dto.request.order.OrderCreateRequest;
import com.api.app.dto.response.order.OrderCreateResponse;
import com.api.app.dto.response.order.OrderSheetResponse;
import com.api.app.service.order.OrderApplicationService;
import com.api.app.service.order.PgSelectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 주문 Controller
 * API 요청/응답 처리 및 검증만 담당합니다.
 * 회원 정보는 SecurityUtil에서 조회하므로 파라미터로 받지 않습니다.
 */
@RestController
@RequestMapping("/api/order")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "주문 관리", description = "주문 생성 및 조회 API")
public class OrderController {

    private final OrderApplicationService orderApplicationService;
    private final PgSelectionService pgSelectionService;

    @Operation(summary = "주문서 조회", description = "장바구니 상품으로 주문서 정보를 조회합니다")
    @Parameter(name = "cartNos", description = "장바구니 번호 목록 (콤마 구분)", required = true, example = "1,2,3")
    @GetMapping("/sheet")
    public ApiResponse<OrderSheetResponse> getOrderSheet(@RequestParam List<Long> cartNos) {
        log.info("주문서 조회 API 호출: cartNos={}", cartNos);
        OrderSheetResponse response = orderApplicationService.getOrderSheet(cartNos);
        return ApiResponse.success(response);
    }

    @Operation(summary = "PG 선택", description = "가중치 기반으로 사용할 PG사를 선택합니다 (결제 전 호출)")
    @GetMapping("/select-pg")
    public ApiResponse<PgSelectionService.PgSelectionResponse> selectPg() {
        PgSelectionService.PgSelectionResponse response = pgSelectionService.selectPg();
        log.info("PG 선택 API: pgCd={}, pgNm={}", response.getPgCd(), response.getPgNm());
        return ApiResponse.success(response);
    }

    @Operation(summary = "주문번호 생성", description = "PG 결제를 위한 주문번호를 미리 생성합니다")
    @GetMapping("/generate-order-no")
    public ApiResponse<Map<String, String>> generateOrderNo() {
        String ordNo = orderApplicationService.generateOrderNo();
        log.info("주문번호 생성 API: ordNo={}", ordNo);

        Map<String, String> result = new HashMap<>();
        result.put("ordNo", ordNo);
        return ApiResponse.success(result);
    }

    @Operation(summary = "주문 생성", description = "결제수단 리스트로 주문 생성 (카드 + 적립금 조합 가능)")
    @PostMapping
    public ApiResponse<OrderCreateResponse> createOrder(
            @Validated @RequestBody OrderCreateRequest request
    ) {
        log.info("주문 생성 API 호출: cartNos={}, payments={}",
            request.getCartNos(), request.getPayments());

        OrderCreateResponse response = orderApplicationService.createOrder(request);
        return ApiResponse.success(response);
    }
}
