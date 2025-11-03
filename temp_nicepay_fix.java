// NicepayPaymentService approvePayment 메서드 수정
@Override
public PgPaymentResponse approvePayment(String paymentKey, String ordNo, String amount) {
    log.debug("나이스페이 결제 승인: paymentKey={}, ordNo={}, amount={}", paymentKey, ordNo, amount);
    try {
        String[] parts = paymentKey.split("\|");
        if (parts.length < 3) {
            log.error("나이스페이 승인 실패: paymentKey 형식 오류. paymentKey={}", paymentKey);
            throw new ApiException(ErrorCode.PAYMENT_FAILED, "나이스페이 인증 정보가 올바르지 않습니다.");
        }
        String tid = parts[0];
        String authToken = parts[1];
        String ediDate = parts[2];
        String signDataInput = authToken + mid + amount + ediDate + merchantKey;
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(signDataInput.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        String signData = hexString.toString();
        log.info("나이스페이 승인 요청: TID={}, MID={}, Amt={}, EdiDate={}", tid, mid, amount, ediDate);
        StringBuilder formBody = new StringBuilder();
        formBody.append("TID=").append(java.net.URLEncoder.encode(tid, "UTF-8"));
        formBody.append("&AuthToken=").append(java.net.URLEncoder.encode(authToken, "UTF-8"));
        formBody.append("&MID=").append(java.net.URLEncoder.encode(mid, "UTF-8"));
        formBody.append("&Amt=").append(java.net.URLEncoder.encode(amount, "UTF-8"));
        formBody.append("&EdiDate=").append(java.net.URLEncoder.encode(ediDate, "UTF-8"));
        formBody.append("&SignData=").append(java.net.URLEncoder.encode(signData, "UTF-8"));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<String> entity = new HttpEntity<>(formBody.toString(), headers);
        String approveUrl = "https://dc1-api.nicepay.co.kr/webapi/pay_process.jsp";
        ResponseEntity<String> response = restTemplate.exchange(approveUrl, HttpMethod.POST, entity, String.class);
        log.info("나이스페이 승인 응답: {}", response.getBody());
        if (response.getStatusCode() == HttpStatus.OK) {
            Map<String, String> responseMap = new HashMap<>();
            String[] pairs = response.getBody().split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=", 2);
                if (keyValue.length == 2) {
                    responseMap.put(keyValue[0], java.net.URLDecoder.decode(keyValue[1], "UTF-8"));
                }
            }
            String resultCode = responseMap.get("ResultCode");
            if ("3001".equals(resultCode)) {
                log.info("나이스페이 결제 승인 성공: ordNo={}, TID={}", ordNo, tid);
                return PgPaymentResponse.builder().pgCd("30").pgNm("나이스페이").paymentKey(tid).ordNo(ordNo).amount(new BigDecimal(amount)).status("DONE").approvalNo(responseMap.get("AuthCode")).pgTxId(tid).method("카드").build();
            } else {
                String resultMsg = responseMap.getOrDefault("ResultMsg", "알 수 없는 오류");
                log.error("나이스페이 승인 실패: resultCode={}, resultMsg={}", resultCode, resultMsg);
                throw new ApiException(ErrorCode.PAYMENT_FAILED, "나이스페이 승인 실패: " + resultMsg);
            }
        } else {
            log.error("나이스페이 승인 실패: statusCode={}", response.getStatusCode());
            throw new ApiException(ErrorCode.PAYMENT_FAILED);
        }
    } catch (ApiException e) {
        throw e;
    } catch (Exception e) {
        log.error("나이스페이 승인 중 오류 발생", e);
        throw new ApiException(ErrorCode.PG_ERROR, e.getMessage());
    }
}
