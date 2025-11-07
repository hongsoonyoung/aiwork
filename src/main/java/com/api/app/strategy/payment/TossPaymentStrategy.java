package com.api.app.strategy.payment;

import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.enums.PAY005;
import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 토스페이먼츠 결제 전략
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TossPaymentStrategy implements PaymentStrategy {

    private final RestTemplate restTemplate;

    @Value("${payment.toss.secret-key:test_sk_zXLkKEypNArWmo50nX3lmeaxYG5R}")
    private String secretKey;

    @Value("${payment.toss.api-url:https://api.tosspayments.com}")
    private String apiUrl;

    @Override
    public String getPgCode() {
        return PAY005.TOSS.getCode();
    }

    @Override
    public void approvePayment(OrderProcessingData data, String paymentKey, String amount) {
        log.info("토스페이먼츠 결제 승인 시작: ordNo={}, amount={}", data.getOrdNo(), amount);

        try {
            // 1. 승인 요청 Body 생성
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("orderId", data.getOrdNo());
            requestBody.put("amount", amount);
            requestBody.put("paymentKey", paymentKey);

            // 2. Authorization 헤더 생성 (Basic Auth)
            String encodedAuth = Base64.getEncoder()
                .encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + encodedAuth);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            // 3. 토스페이먼츠 승인 API 호출
            String url = apiUrl + "/v1/payments/confirm";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                log.error("토스페이먼츠 승인 실패: status={}, body={}", response.getStatusCode(), response.getBody());
                throw new ApiException(ErrorCode.PAYMENT_APPROVAL_FAILED, "결제 승인에 실패했습니다.");
            }

            // 4. 승인 결과 파싱
            Map<String, Object> responseBody = response.getBody();
            String approvalNo = (String) responseBody.get("approvalNumber");
            String transactionId = (String) responseBody.get("transactionKey");

            // 5. ProcessingData에 PG 정보 설정
            data.setPgInfo(transactionId, approvalNo, getPgCode());

            log.info("토스페이먼츠 결제 승인 완료: ordNo={}, approvalNo={}", data.getOrdNo(), approvalNo);

        } catch (Exception e) {
            log.error("토스페이먼츠 결제 승인 오류: ordNo={}", data.getOrdNo(), e);
            throw new ApiException(ErrorCode.PAYMENT_APPROVAL_FAILED, "결제 승인 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    @Override
    public void cancelPayment(String pgTrxId, String cancelReason) {
        log.info("토스페이먼츠 결제 취소 시작: pgTrxId={}", pgTrxId);

        try {
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("cancelReason", cancelReason);

            String encodedAuth = Base64.getEncoder()
                .encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + encodedAuth);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            String url = apiUrl + "/v1/payments/" + pgTrxId + "/cancel";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                log.error("토스페이먼츠 취소 실패: status={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_CANCEL_FAILED, "결제 취소에 실패했습니다.");
            }

            log.info("토스페이먼츠 결제 취소 완료: pgTrxId={}", pgTrxId);

        } catch (Exception e) {
            log.error("토스페이먼츠 결제 취소 오류: pgTrxId={}", pgTrxId, e);
            throw new ApiException(ErrorCode.PAYMENT_CANCEL_FAILED, "결제 취소 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    @Override
    public void partialCancelPayment(String pgTrxId, String cancelAmount, String cancelReason) {
        log.info("토스페이먼츠 부분 취소 시작: pgTrxId={}, amount={}", pgTrxId, cancelAmount);

        try {
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("cancelReason", cancelReason);
            requestBody.put("cancelAmount", cancelAmount);

            String encodedAuth = Base64.getEncoder()
                .encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + encodedAuth);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            String url = apiUrl + "/v1/payments/" + pgTrxId + "/cancel";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                log.error("토스페이먼츠 부분 취소 실패: status={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_CANCEL_FAILED, "부분 취소에 실패했습니다.");
            }

            log.info("토스페이먼츠 부분 취소 완료: pgTrxId={}", pgTrxId);

        } catch (Exception e) {
            log.error("토스페이먼츠 부분 취소 오류: pgTrxId={}", pgTrxId, e);
            throw new ApiException(ErrorCode.PAYMENT_CANCEL_FAILED, "부분 취소 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
}
