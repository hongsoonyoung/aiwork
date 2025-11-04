package com.eclat.petal.payment.controller;

import com.eclat.petal.common.dto.ApiResponse;
import com.eclat.petal.common.exception.ApiException;
import com.eclat.petal.common.exception.ErrorCode;
import com.eclat.petal.order.dto.OrderCreateRequest;
import com.eclat.petal.order.dto.OrderCreateResponse;
import com.eclat.petal.order.service.OrderService;
import com.eclat.petal.payment.dto.PaymentApproveRequest;
import com.eclat.petal.payment.dto.PgPaymentRequest;
import com.eclat.petal.payment.dto.PgPaymentResponse;
import com.eclat.petal.payment.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 결제 Controller
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@RestController
@RequestMapping("/payment")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "결제 관리", description = "PG 결제 API")
public class PaymentController {

    private final PgSelectionService pgSelectionService;
    private final TossPaymentService tossPaymentService;
    private final InicisPaymentService inicisPaymentService;
    private final NicepayPaymentService nicepayPaymentService;
    private final OrderService orderService;

    @Operation(summary = "PG 선택", description = "가중치 기반 PG 선택")
    @GetMapping("/pg/select")
    public ApiResponse<Map<String, Object>> selectPg(
            @RequestParam(required = false) BigDecimal payAmt
    ) {
        log.info("PG 선택 API 호출: payAmt={}", payAmt);

        String pgCd = pgSelectionService.selectPgByWeight();
        Map<String, Object> pgInfo = pgSelectionService.getPgInfo(pgCd);

        Map<String, Object> result = new HashMap<>();
        result.put("pgCd", pgCd);
        result.put("pgNm", pgInfo.get("pgNm"));

        // 토스페이먼츠인 경우 clientKey 추가
        if ("10".equals(pgCd)) {
            result.put("clientKey", tossPaymentService.getClientKey());
        }

        return ApiResponse.success(result);
    }

    @Operation(summary = "결제 준비", description = "PG 결제 준비 (결제창 호출을 위한 정보 생성)")
    @PostMapping("/prepare")
    public ApiResponse<PgPaymentResponse> preparePayment(@RequestBody @Valid PgPaymentRequest request) {
        log.info("결제 준비 API 호출: ordNo={}, amount={}", request.getOrdNo(), request.getAmount());

        // PG 선택
        String pgCd = pgSelectionService.selectPgByWeight();
        PgService pgService = getPgService(pgCd);

        // 결제 준비
        PgPaymentResponse response = pgService.preparePayment(request);

        return ApiResponse.success(response);
    }

    @Operation(summary = "결제 승인", description = "PG 결제 승인")
    @PostMapping("/approve")
    public ApiResponse<PgPaymentResponse> approvePayment(
            @RequestParam String pgCd,
            @RequestParam String paymentKey,
            @RequestParam String ordNo,
            @RequestParam String amount
    ) {
        log.info("결제 승인 API 호출: pgCd={}, ordNo={}, amount={}", pgCd, ordNo, amount);

        PgService pgService = getPgService(pgCd);
        PgPaymentResponse response = pgService.approvePayment(paymentKey, ordNo, amount);

        return ApiResponse.success(response);
    }

    @Operation(summary = "결제 취소", description = "PG 결제 취소")
    @PostMapping("/cancel")
    public ApiResponse<PgPaymentResponse> cancelPayment(
            @RequestParam String pgCd,
            @RequestParam String paymentKey,
            @RequestParam String cancelReason
    ) {
        log.info("결제 취소 API 호출: pgCd={}, paymentKey={}", pgCd, paymentKey);

        PgService pgService = getPgService(pgCd);
        PgPaymentResponse response = pgService.cancelPayment(paymentKey, cancelReason);

        return ApiResponse.success(response);
    }

    @Operation(summary = "나이스페이 SignData 생성", description = "나이스페이 결제를 위한 SHA-256 해시 SignData 생성")
    @GetMapping("/nicepay/sign")
    public ApiResponse<Map<String, String>> generateNicepaySignData(
            @RequestParam String ediDate,
            @RequestParam String mid,
            @RequestParam String amt
    ) {
        log.info("나이스페이 SignData 생성 API 호출: ediDate={}, mid={}, amt={}", ediDate, mid, amt);

        String signData = nicepayPaymentService.generateSignData(ediDate, mid, amt);

        Map<String, String> result = new HashMap<>();
        result.put("signData", signData);
        result.put("ediDate", ediDate);

        return ApiResponse.success(result);
    }


    @Operation(summary = "이니시스 해시 생성", description = "이니시스 결제를 위한 SHA-256 해시 생성")
    @GetMapping("/inicis/hash")
    public ApiResponse<Map<String, String>> generateInicisHash(
            @RequestParam String oid,
            @RequestParam String price,
            @RequestParam String timestamp
    ) {
        log.info("이니시스 해시 생성 API 호출: oid={}, price={}, timestamp={}", oid, price, timestamp);

        Map<String, String> result = new HashMap<>();
        result.put("signature", inicisPaymentService.generateSignature(oid, price, timestamp));
        result.put("verification", inicisPaymentService.generateVerification(oid, price, timestamp));
        result.put("mKey", inicisPaymentService.generateMKey());
        result.put("timestamp", timestamp);

        return ApiResponse.success(result);
    }

    @Operation(summary = "결제 승인 및 주문 생성", description = "PG 결제 승인 후 주문 생성")
    @PostMapping("/approve-and-order")
    public ApiResponse<OrderCreateResponse> approvePaymentAndCreateOrder(
            @RequestBody @Valid PaymentApproveRequest request,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("결제 승인 및 주문 생성 API 호출: mbrNo={}, ordNo={}, amount={}", mbrNo, request.getOrdNo(), request.getAmount());

        // 1. PG 결제 승인
        PgService pgService = getPgService(request.getPgCd());
        PgPaymentResponse pgResponse;

        if ("30".equals(request.getPgCd())) {
            // 나이스페이: tid, authToken, ediDate, signature 필요
            String[] parts = request.getPaymentKey().split("\\|");
            String tid = parts.length > 0 ? parts[0] : request.getTxTid();
            String authToken = parts.length > 1 ? parts[1] : request.getAuthToken();
            String ediDate = parts.length > 2 && parts[2] != null && !parts[2].isEmpty()
                ? parts[2]
                : java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String signature = request.getSignature();

            // signature가 없으면 생성
            if (signature == null || signature.isEmpty()) {
                signature = nicepayPaymentService.generateSignData(ediDate, "nicepay00m", request.getAmount());
            }

            log.info("나이스페이 승인 요청: tid={}, authToken={}, ediDate={}, signature={}",
                    tid, authToken, ediDate, signature);

            // 나이스페이 전용 승인 처리
            pgResponse = ((NicepayPaymentService) pgService).approveNicepayPayment(
                    tid, authToken, ediDate, signature, request.getOrdNo(), request.getAmount()
            );
        } else {
            pgResponse = pgService.approvePayment(
                    request.getPaymentKey(),
                    request.getOrdNo(),
                    request.getAmount()
            );
        }

        log.info("PG 결제 승인 완료: ordNo={}, approvalNo={}", request.getOrdNo(), pgResponse.getApprovalNo());

        // 2. 주문 생성 (PG 승인 정보 포함)
        OrderCreateRequest orderRequest = OrderCreateRequest.builder()
                .cartNos(request.getCartNos())
                .rcvrNm(request.getRcvrNm())
                .rcvrTelNo(request.getRcvrTelNo())
                .dlvyAddr(request.getDlvyAddr())
                .dlvyAddrDtl(request.getDlvyAddrDtl())
                .dlvyZipCd(request.getDlvyZipCd())
                .usePointAmt(request.getUsePointAmt() != null ? request.getUsePointAmt() : BigDecimal.ZERO)
                .cardPayAmt(new BigDecimal(request.getAmount()))
                .build();

        // PG 승인 완료 후 주문 생성 (주문번호는 PG 인증에 사용한 orderId 사용)
        OrderCreateResponse orderResponse = orderService.createOrderWithPgApproval(
                mbrNo,
                request.getOrdNo(),
                orderRequest,
                pgResponse.getPaymentKey(),
                pgResponse.getApprovalNo(),
                pgResponse.getPgTxId()
        );

        log.info("주문 생성 완료: ordNo={}", orderResponse.getOrdNo());

        return ApiResponse.success(orderResponse);
    }

    /**
     * PG 코드에 따라 PG 서비스 반환
     * @param pgCd PG 코드
     * @return PG 서비스
     */
    private PgService getPgService(String pgCd) {
        return switch (pgCd) {
            case "10" -> tossPaymentService;
            case "20" -> inicisPaymentService;
            case "30" -> nicepayPaymentService;
            default -> throw new ApiException(ErrorCode.INVALID_PARAMETER, "지원하지 않는 PG입니다: " + pgCd);
        };
    }
}
