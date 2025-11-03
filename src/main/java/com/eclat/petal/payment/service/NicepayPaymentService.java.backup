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
import java.security.MessageDigest;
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

    @Value("${payment.nicepay.mid:nicepay00m}")
    private String mid;

    @Value("${payment.nicepay.secret-key:33F49GnCMS1mFYlGXisbUDzVf2ATWCl9k3R++d5hDd3Frmuos/XLx8XhXpe+LDYAbpGKZYSwtlyyLOtS/8aD7A==}")
    private String secretKey;

    @Value("${payment.nicepay.merchant-key:EYzu8jGGMfqaDEp76gSckuvnaHHu+bC4opsSN6lHv3b2lurNYkVXrZ7Z1AoqQnXI3eLuaUFyoRNC6FkrzVjceg==}")
    private String merchantKey;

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
                .paymentKey(mid) // Client ID 전달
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

    /**
     * 나이스페이 SignData 생성
     * SignData = SHA-256(EdiDate + MID + Amt + MerchantKey)
     * @param ediDate 전문 생성일시 (YYYYMMDDHHMISS)
     * @param mid 가맹점 ID
     * @param amt 결제금액
     * @return SHA-256 해시 결과 (hex string)
     */
    public String generateSignData(String ediDate, String mid, String amt) {
        try {
            String data = ediDate + mid + amt + merchantKey;

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));

            // byte 배열을 hex string으로 변환
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            String signData = hexString.toString();
            log.debug("SignData 생성 완료: ediDate={}, mid={}, amt={}, signData={}", ediDate, mid, amt, signData);

            return signData;
        } catch (Exception e) {
            log.error("SignData 생성 실패", e);
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "SignData 생성에 실패했습니다");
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
