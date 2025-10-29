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
import java.util.HashMap;
import java.util.Map;

/**
 * 나이스페이 결제 서비스
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NicepayPaymentService implements PgService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${payment.nicepay.client-id:nictest00m}")
    private String clientId;

    @Value("${payment.nicepay.secret-key:33F49GnCMS1mFYlGXisbUDzVf2ATWCl9k3R++d5hDd3Frmuos/XLx8XhXpe+LDYAbpGKZYSwtlyyLOtS/8aD7A==}")
    private String secretKey;

    private static final String NICEPAY_API_URL = "https://api.nicepay.co.kr/v1/";

    @Override
    public String getPgCode() {
        return "30"; // 나이스페이 코드
    }

    @Override
    public PgPaymentResponse preparePayment(PgPaymentRequest request) {
        log.debug("나이스페이 결제 준비: ordNo={}, amount={}", request.getOrdNo(), request.getAmount());

        // 나이스페이는 클라이언트에서 직접 결제창을 호출
        return PgPaymentResponse.builder()
                .pgCd("30")
                .pgNm("나이스페이")
                .ordNo(request.getOrdNo())
                .amount(request.getAmount())
                .status("READY")
                .paymentKey(clientId) // Client ID 전달
                .build();
    }

    @Override
    public PgPaymentResponse approvePayment(String paymentKey, String ordNo, String amount) {
        log.debug("나이스페이 결제 승인: paymentKey={}, ordNo={}, amount={}", paymentKey, ordNo, amount);

        try {
            // 승인 요청 파라미터
            Map<String, Object> params = new HashMap<>();
            params.put("tid", paymentKey); // 나이스페이에서는 tid
            params.put("orderId", ordNo);
            params.put("amount", Integer.parseInt(amount));

            // HTTP Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + java.util.Base64.getEncoder()
                    .encodeToString((clientId + ":" + secretKey).getBytes()));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(params, headers);

            // 나이스페이 승인 API 호출
            String approveUrl = NICEPAY_API_URL + "payments/" + paymentKey;
            ResponseEntity<String> response = restTemplate.exchange(
                    approveUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = objectMapper.readValue(response.getBody(), Map.class);

                String resultCode = responseBody.get("resultCode").toString();
                if ("0000".equals(resultCode)) {
                    log.info("나이스페이 결제 승인 성공: ordNo={}", ordNo);

                    return PgPaymentResponse.builder()
                            .pgCd("30")
                            .pgNm("나이스페이")
                            .paymentKey(paymentKey)
                            .ordNo(ordNo)
                            .amount(new BigDecimal(amount))
                            .status("DONE")
                            .approvalNo(responseBody.get("authCode").toString())
                            .pgTxId(responseBody.get("tid").toString())
                            .method("카드")
                            .build();
                } else {
                    log.error("나이스페이 승인 실패: resultCode={}, resultMsg={}", resultCode, responseBody.get("resultMsg"));
                    throw new ApiException(ErrorCode.PAYMENT_FAILED);
                }
            } else {
                log.error("나이스페이 승인 실패: statusCode={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_FAILED);
            }

        } catch (Exception e) {
            log.error("나이스페이 승인 중 오류 발생", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }

    @Override
    public PgPaymentResponse cancelPayment(String paymentKey, String cancelReason) {
        log.debug("나이스페이 결제 취소: paymentKey={}, reason={}", paymentKey, cancelReason);

        try {
            // 취소 요청 파라미터
            Map<String, Object> params = new HashMap<>();
            params.put("tid", paymentKey);
            params.put("reason", cancelReason);

            // HTTP Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + java.util.Base64.getEncoder()
                    .encodeToString((clientId + ":" + secretKey).getBytes()));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(params, headers);

            // 나이스페이 취소 API 호출
            String cancelUrl = NICEPAY_API_URL + "payments/" + paymentKey + "/cancel";
            ResponseEntity<String> response = restTemplate.exchange(
                    cancelUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = objectMapper.readValue(response.getBody(), Map.class);

                String resultCode = responseBody.get("resultCode").toString();
                if ("0000".equals(resultCode)) {
                    log.info("나이스페이 결제 취소 성공: paymentKey={}", paymentKey);

                    return PgPaymentResponse.builder()
                            .pgCd("30")
                            .pgNm("나이스페이")
                            .paymentKey(paymentKey)
                            .status("CANCELED")
                            .build();
                } else {
                    log.error("나이스페이 취소 실패: resultCode={}, resultMsg={}", resultCode, responseBody.get("resultMsg"));
                    throw new ApiException(ErrorCode.PAYMENT_FAILED);
                }
            } else {
                log.error("나이스페이 취소 실패: statusCode={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_FAILED);
            }

        } catch (Exception e) {
            log.error("나이스페이 취소 중 오류 발생", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }
}
