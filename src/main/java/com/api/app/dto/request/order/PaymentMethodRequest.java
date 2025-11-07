package com.api.app.dto.request.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 결제수단 요청 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodRequest {

    @NotNull(message = "결제방식 코드를 입력해주세요")
    private String payMthCd;        // 결제방식 코드 (10:카드, 30:적립금)

    @NotNull(message = "결제금액을 입력해주세요")
    private BigDecimal amount;      // 결제금액

    private String pgCd;            // PG사 코드 (카드 결제인 경우 필수)
    private String paymentKey;      // PG 결제 키 (카드 결제인 경우 필수)
}
