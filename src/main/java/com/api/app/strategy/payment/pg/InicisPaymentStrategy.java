package com.api.app.strategy.payment.pg;

import com.api.app.enums.PAY005;
import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 이니시스(KG이니시스) PG 전략
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class InicisPaymentStrategy implements PgPaymentStrategy {

    private final RestTemplate restTemplate;

    @Value("${payment.inicis.mid:}")
    private String mid;

    @Value("${payment.inicis.sign-key:}")
    private String signKey;

    @Value("${payment.inicis.api-url:https://iniapi.inicis.com}")
    private String apiUrl;

    private String approvalNo;

    @Override
    public String getPgCode() {
        return PAY005.INICIS.getCode();
    }

    @Override
    public String approvePayment(String ordNo, String paymentKey, String amount) {
        log.info("이니시스 결제 승인 시작: ordNo={}, amount={}", ordNo, amount);

        try {
            // TODO: 이니시스 API 명세에 맞게 구현 필요
            // 1. 승인 요청 Body 생성
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("mid", mid);
            requestBody.put("oid", ordNo);
            requestBody.put("price", amount);
            requestBody.put("tid", paymentKey);
            // signKey 기반 해시 생성 등 추가 필요

            // 2. HTTP 헤더 설정
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            // 3. 이니시스 승인 API 호출
            String url = apiUrl + "/v1/payments/confirm";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                log.error("이니시스 승인 실패: status={}, body={}", response.getStatusCode(), response.getBody());
                throw new ApiException(ErrorCode.PAYMENT_APPROVAL_FAILED, "결제 승인에 실패했습니다.");
            }

            // 4. 승인 결과 파싱 (API 명세에 맞게 수정 필요)
            Map<String, Object> responseBody = response.getBody();
            this.approvalNo = (String) responseBody.get("applNum");
            String transactionId = (String) responseBody.get("tid");

            log.info("이니시스 결제 승인 완료: ordNo={}, approvalNo={}, transactionId={}",
                ordNo, approvalNo, transactionId);

            return transactionId;

        } catch (Exception e) {
            log.error("이니시스 결제 승인 오류: ordNo={}", ordNo, e);
            throw new ApiException(ErrorCode.PAYMENT_APPROVAL_FAILED,
                "결제 승인 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    @Override
    public String getApprovalNo() {
        return this.approvalNo;
    }

    @Override
    public void cancelPayment(String pgTrxId, String cancelAmount, String cancelReason) {
        log.info("이니시스 결제 취소 시작: pgTrxId={}, amount={}", pgTrxId, cancelAmount);

        try {
            // TODO: 이니시스 API 명세에 맞게 구현 필요
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("mid", mid);
            requestBody.put("tid", pgTrxId);
            requestBody.put("msg", cancelReason);
            if (!"0".equals(cancelAmount)) {
                requestBody.put("price", cancelAmount);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            String url = apiUrl + "/v1/payments/cancel";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                log.error("이니시스 취소 실패: status={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_CANCEL_FAILED, "결제 취소에 실패했습니다.");
            }

            log.info("이니시스 결제 취소 완료: pgTrxId={}", pgTrxId);

        } catch (Exception e) {
            log.error("이니시스 결제 취소 오류: pgTrxId={}", pgTrxId, e);
            throw new ApiException(ErrorCode.PAYMENT_CANCEL_FAILED,
                "결제 취소 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
}
