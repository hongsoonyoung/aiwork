package com.eclat.petal.payment.service;

import com.eclat.petal.common.exception.ApiException;
import com.eclat.petal.common.exception.ErrorCode;
import com.eclat.petal.payment.dto.PgPaymentRequest;
import com.eclat.petal.payment.dto.PgPaymentResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 토스페이먼츠 결제 서비스
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TossPaymentService implements PgService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${payment.toss.secret-key:test_sk_zXLkKEypNArWmo50nX3lmeaxYG5R}")
    private String secretKey;

    @Value("${payment.toss.client-key:test_ck_zXLkKEypNArWmo50nX3lmeaxYG5R}")
    private String clientKey;

    private static final String TOSS_API_URL = "https://api.tosspayments.com/v1/payments";

    @Override
    public String getPgCode() {
        return "10"; // 토스페이먼츠 코드
    }

    @Override
    public PgPaymentResponse preparePayment(PgPaymentRequest request) {
        log.debug("토스페이먼츠 결제 준비: ordNo={}, amount={}", request.getOrdNo(), request.getAmount());

        // 토스페이먼츠는 클라이언트에서 직접 결제창을 호출하므로
        // 백엔드에서는 clientKey만 전달
        return PgPaymentResponse.builder()
                .pgCd("10")
                .pgNm("토스페이먼츠")
                .ordNo(request.getOrdNo())
                .amount(request.getAmount())
                .status("READY")
                .paymentKey(clientKey) // 클라이언트 키 전달
                .build();
    }

    @Override
    public PgPaymentResponse approvePayment(String paymentKey, String ordNo, String amount) {
        log.debug("토스페이먼츠 결제 승인: paymentKey={}, ordNo={}, amount={}", paymentKey, ordNo, amount);

        try {
            // 승인 요청 Body
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("paymentKey", paymentKey);
            requestBody.put("orderId", ordNo);
            requestBody.put("amount", amount);

            // Authorization 헤더 생성 (Basic Auth)
            String auth = secretKey + ":";
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));

            // HTTP Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + encodedAuth);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            // 토스페이먼츠 승인 API 호출
            String approveUrl = TOSS_API_URL + "/confirm";
            ResponseEntity<String> response = restTemplate.exchange(
                    approveUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                // 응답 파싱
                Map<String, Object> responseBody = objectMapper.readValue(response.getBody(), Map.class);

                log.info("토스페이먼츠 응답 전체: {}", responseBody);

                // Null 체크 및 안전한 변환
                String approvedAt = responseBody.get("approvedAt") != null ? responseBody.get("approvedAt").toString() : null;
                String transactionKey = responseBody.get("transactionKey") != null ? responseBody.get("transactionKey").toString() : paymentKey;
                String method = responseBody.get("method") != null ? responseBody.get("method").toString() : "CARD";

                log.info("토스페이먼츠 결제 승인 성공: ordNo={}, approvalNo={}, transactionKey={}", ordNo, approvedAt, transactionKey);

                return PgPaymentResponse.builder()
                        .pgCd("10")
                        .pgNm("토스페이먼츠")
                        .paymentKey(paymentKey)
                        .ordNo(ordNo)
                        .amount(new BigDecimal(amount))
                        .status("DONE")
                        .approvalNo(approvedAt)
                        .pgTxId(transactionKey)
                        .method(method)
                        .build();
            } else {
                log.error("토스페이먼츠 승인 실패: statusCode={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_FAILED);
            }

        } catch (Exception e) {
            log.error("토스페이먼츠 승인 중 오류 발생", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }

    @Override
    public PgPaymentResponse cancelPayment(String paymentKey, String cancelReason) {
        log.debug("토스페이먼츠 결제 취소: paymentKey={}, reason={}", paymentKey, cancelReason);

        try {
            // 취소 요청 Body
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("cancelReason", cancelReason);

            // Authorization 헤더 생성
            String auth = secretKey + ":";
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));

            // HTTP Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + encodedAuth);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            // 토스페이먼츠 취소 API 호출
            String cancelUrl = TOSS_API_URL + "/" + paymentKey + "/cancel";
            ResponseEntity<String> response = restTemplate.exchange(
                    cancelUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = objectMapper.readValue(response.getBody(), Map.class);

                log.info("토스페이먼츠 결제 취소 성공: paymentKey={}", paymentKey);

                return PgPaymentResponse.builder()
                        .pgCd("10")
                        .pgNm("토스페이먼츠")
                        .paymentKey(paymentKey)
                        .status("CANCELED")
                        .build();
            } else {
                log.error("토스페이먼츠 취소 실패: statusCode={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_FAILED);
            }

        } catch (Exception e) {
            log.error("토스페이먼츠 취소 중 오류 발생", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }

    /**
     * 클라이언트 키 반환 (프론트엔드용)
     * @return 클라이언트 키
     */
    public String getClientKey() {
        return clientKey;
    }
}
