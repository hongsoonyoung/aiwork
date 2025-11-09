package com.api.app.entity.payment;

import com.api.app.enums.PAY002;
import com.api.app.enums.PAY003;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 결제 기본 Entity (OP_PAY_BASE)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentBase {

    @Setter
    private Long payNo;                // 결제번호 (PK, Sequence)
    private String ordNo;              // 주문번호
    private String clmNo;              // 클레임번호
    private String ordDtlGbCd;         // 주문내역구분코드 (10:주문, 20:취소)
    private String payMthCd;           // 결제방식코드 (10:카드, 30:적립금)
    private BigDecimal payAmt;         // 결제금액
    private String payStatCd;          // 결제상태코드
    private BigDecimal rfdPsbAmt;      // 환불가능금액
    private LocalDateTime payDtm;      // 결제일시

    // 시스템 컬럼
    private String sysRegId;           // 등록자
    private LocalDateTime sysRegDtm;   // 등록일시
    private String sysModId;           // 수정자
    private LocalDateTime sysModDtm;   // 수정일시

    /**
     * 환불 가능 여부
     */
    public boolean isRefundable() {
        return rfdPsbAmt != null && rfdPsbAmt.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 부분 환불 가능 여부
     */
    public boolean isPartialRefundable(BigDecimal amount) {
        return isRefundable() && rfdPsbAmt.compareTo(amount) >= 0;
    }

    /**
     * 카드 결제 여부
     */
    public boolean isCardPayment() {
        PAY002 paymentMethod = PAY002.findByCode(payMthCd);
        return paymentMethod.isCardPayment();
    }

    /**
     * 적립금 결제 여부
     */
    public boolean isPointPayment() {
        PAY002 paymentMethod = PAY002.findByCode(payMthCd);
        return paymentMethod.isPointPayment();
    }
}
