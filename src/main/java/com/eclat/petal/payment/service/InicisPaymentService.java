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
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;


/**
 * 이니시스 결제 서비스
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class InicisPaymentService implements PgService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${payment.inicis.mid:INIpayTest}")
    private String mid;

    @Value("${payment.inicis.sign-key:SU5JTElURV9UUklQTEVERVNfS0VZU1RS}")
    private String signKey;

    private static final String INICIS_API_URL = "https://iniapi.inicis.com/api/v1/";

    @Override
    public String getPgCode() {
        return "20"; // 이니시스 코드
    }

    @Override
    public PgPaymentResponse preparePayment(PgPaymentRequest request) {
        log.debug("이니시스 결제 준비: ordNo={}, amount={}", request.getOrdNo(), request.getAmount());

        // 이니시스는 클라이언트에서 직접 결제창을 호출
        return PgPaymentResponse.builder()
                .pgCd("20")
                .pgNm("이니시스")
                .ordNo(request.getOrdNo())
                .amount(request.getAmount())
                .status("READY")
                .paymentKey(mid) // MID 전달
                .build();
    }

    @Override
    public PgPaymentResponse approvePayment(String paymentKey, String ordNo, String amount) {
        log.debug("이니시스 결제 승인: paymentKey={}, ordNo={}, amount={}", paymentKey, ordNo, amount);

        try {
            // 승인 요청 파라미터
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("type", "Capture");
            params.add("paymethod", "Card");
            params.add("timestamp", String.valueOf(System.currentTimeMillis()));
            params.add("clientIp", "127.0.0.1");
            params.add("mid", mid);
            params.add("tid", paymentKey); // 이니시스에서는 tid
            params.add("moid", ordNo);
            params.add("price", amount);

            // HTTP Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

            // 이니시스 승인 API 호출
            String approveUrl = INICIS_API_URL + "payment";
            ResponseEntity<String> response = restTemplate.exchange(
                    approveUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = objectMapper.readValue(response.getBody(), Map.class);

                String resultCode = responseBody.get("resultCode").toString();
                if ("00".equals(resultCode)) {
                    log.info("이니시스 결제 승인 성공: ordNo={}", ordNo);

                    return PgPaymentResponse.builder()
                            .pgCd("20")
                            .pgNm("이니시스")
                            .paymentKey(paymentKey)
                            .ordNo(ordNo)
                            .amount(new BigDecimal(amount))
                            .status("DONE")
                            .approvalNo(responseBody.get("applDate").toString())
                            .pgTxId(responseBody.get("tid").toString())
                            .method("카드")
                            .build();
                } else {
                    log.error("이니시스 승인 실패: resultCode={}, resultMsg={}", resultCode, responseBody.get("resultMsg"));
                    throw new ApiException(ErrorCode.PAYMENT_FAILED);
                }
            } else {
                log.error("이니시스 승인 실패: statusCode={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_FAILED);
            }

        } catch (Exception e) {
            log.error("이니시스 승인 중 오류 발생", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }

    @Override
    public PgPaymentResponse cancelPayment(String paymentKey, String cancelReason) {
        log.debug("이니시스 결제 취소: paymentKey={}, reason={}", paymentKey, cancelReason);

        try {
            // 취소 요청 파라미터
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("type", "Refund");
            params.add("paymethod", "Card");
            params.add("timestamp", String.valueOf(System.currentTimeMillis()));
            params.add("clientIp", "127.0.0.1");
            params.add("mid", mid);
            params.add("tid", paymentKey);
            params.add("msg", cancelReason);

            // HTTP Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

            // 이니시스 취소 API 호출
            String cancelUrl = INICIS_API_URL + "refund";
            ResponseEntity<String> response = restTemplate.exchange(
                    cancelUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = objectMapper.readValue(response.getBody(), Map.class);

                String resultCode = responseBody.get("resultCode").toString();
                if ("00".equals(resultCode)) {
                    log.info("이니시스 결제 취소 성공: paymentKey={}", paymentKey);

                    return PgPaymentResponse.builder()
                            .pgCd("20")
                            .pgNm("이니시스")
                            .paymentKey(paymentKey)
                            .status("CANCELED")
                            .build();
                } else {
                    log.error("이니시스 취소 실패: resultCode={}, resultMsg={}", resultCode, responseBody.get("resultMsg"));
                    throw new ApiException(ErrorCode.PAYMENT_FAILED);
                }
            } else {
                log.error("이니시스 취소 실패: statusCode={}", response.getStatusCode());
                throw new ApiException(ErrorCode.PAYMENT_FAILED);
            }

        } catch (Exception e) {
            log.error("이니시스 취소 중 오류 발생", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }

    /**
     * 이니시스 Signature 생성 (SHA-256)
     * @param oid 주문번호
     * @param price 결제금액
     * @param timestamp 타임스탬프
     * @return Signature
     */
    public String generateSignature(String oid, String price, String timestamp) {
        try {
            String data = "oid=" + oid + "&price=" + price + "&timestamp=" + timestamp;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("이니시스 Signature 생성 실패", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }

    /**
     * 이니시스 Verification 생성 (SHA-256)
     * @param oid 주문번호
     * @param price 결제금액
     * @param timestamp 타임스탬프
     * @return Verification
     */
    public String generateVerification(String oid, String price, String timestamp) {
        try {
            String data = "oid=" + oid + "&price=" + price + "&signkey=" + signKey + "&timestamp=" + timestamp;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("이니시스 Verification 생성 실패", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }

    /**
     * 이니시스 MKey 생성 (SHA-256)
     * @return MKey
     */
    public String generateMKey() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(signKey.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("이니시스 MKey 생성 실패", e);
            throw new ApiException(ErrorCode.PG_ERROR);
        }
    }
}
