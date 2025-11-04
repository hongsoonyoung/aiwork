package com.eclat.petal.order.controller;

import com.eclat.petal.common.dto.ApiResponse;
import com.eclat.petal.order.dto.OrderCreateRequest;
import com.eclat.petal.order.dto.OrderCreateResponse;
import com.eclat.petal.order.dto.OrderDetailResponse;
import com.eclat.petal.order.dto.OrderSheetResponse;
import com.eclat.petal.order.dto.PgSelectionResponse;
import com.eclat.petal.order.service.OrderService;
import com.eclat.petal.order.service.OrderSheetService;

import java.util.HashMap;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@RestController
@RequestMapping("/order")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "주문 관리", description = "주문 API")
public class OrderController {

    private final OrderSheetService orderSheetService;
    private final OrderService orderService;

    @Operation(summary = "주문번호 생성", description = "PG 결제를 위한 주문번호를 미리 생성합니다 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "생성 성공"
            )
    })
    @GetMapping("/generate-order-no")
    public ApiResponse<Map<String, String>> generateOrderNo() {
        String ordNo = orderService.generateOrderNo();
        log.info("주문번호 생성: ordNo={}", ordNo);

        Map<String, String> result = new HashMap<>();
        result.put("ordNo", ordNo);
        return ApiResponse.success(result);
    }

    @Operation(summary = "주문서 조회", description = "선택한 장바구니 상품의 주문서 정보를 조회합니다 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = OrderSheetResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @GetMapping("/sheet")
    public ApiResponse<OrderSheetResponse> getOrderSheet(
            @RequestParam List<Long> cartNos,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("주문서 조회 API 호출: mbrNo={}, cartNos={}", mbrNo, cartNos);

        OrderSheetResponse orderSheet = orderSheetService.getOrderSheet(mbrNo, cartNos);
        return ApiResponse.success(orderSheet);
    }

    @Operation(summary = "주문 생성", description = "장바구니 상품으로 주문을 생성합니다 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "주문 생성 성공",
                    content = @Content(schema = @Schema(implementation = OrderCreateResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "주문 생성 실패"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @PostMapping
    public ApiResponse<OrderCreateResponse> createOrder(
            @RequestBody OrderCreateRequest request,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("주문 생성 API 호출: mbrNo={}, cartNos={}", mbrNo, request.getCartNos());

        OrderCreateResponse result = orderService.createOrder(mbrNo, request);
        return ApiResponse.success(result);
    }

    @Operation(summary = "주문 목록 조회", description = "회원의 주문 목록을 조회합니다 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @GetMapping("/list")
    public ApiResponse<List<Map<String, Object>>> getOrderList(
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("주문 목록 조회 API 호출: mbrNo={}", mbrNo);

        List<Map<String, Object>> result = orderService.getOrderList(mbrNo);
        return ApiResponse.success(result);
    }

    @Operation(summary = "주문 상세 조회", description = "주문번호로 주문 상세 정보를 조회합니다 (로그인 필요)")
    @Parameter(name = "ordNo", description = "주문번호", required = true, example = "20251028O000001")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = OrderDetailResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "주문을 찾을 수 없음"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @GetMapping("/{ordNo}")
    public ApiResponse<OrderDetailResponse> getOrderDetail(
            @PathVariable String ordNo,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("주문 상세 조회 API 호출: ordNo={}, mbrNo={}", ordNo, mbrNo);

        OrderDetailResponse result = orderService.getOrderDetail(ordNo, mbrNo);
        return ApiResponse.success(result);
    }

    @Operation(summary = "클레임 신청", description = "주문 취소/반품/교환 신청 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "신청 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "신청 실패"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @PostMapping("/claim")
    public ApiResponse<Map<String, String>> createClaim(
            @RequestBody Map<String, Object> request,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        String ordNo = (String) request.get("ordNo");
        String ordGoodsSeq = (String) request.get("ordGoodsSeq");
        String ordProcSeq = (String) request.get("ordProcSeq");
        Integer claimQty = (Integer) request.get("claimQty");
        String claimReason = (String) request.get("claimReason");
        String claimType = (String) request.get("claimType");

        log.info("클레임 신청 API 호출: ordNo={}, ordGoodsSeq={}, ordProcSeq={}, claimType={}, mbrNo={}",
                 ordNo, ordGoodsSeq, ordProcSeq, claimType, mbrNo);

        String clmNo = orderService.createClaim(mbrNo, ordNo, ordGoodsSeq, ordProcSeq, claimQty, claimReason, claimType);

        Map<String, String> result = new HashMap<>();
        result.put("clmNo", clmNo);
        result.put("message", "클레임이 정상적으로 접수되었습니다.");

        return ApiResponse.success(result);
    }
}
