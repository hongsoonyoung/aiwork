package com.api.app.entity.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 주문 기본 Entity (OP_ORD_BASE)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderBase {

    private String ordNo;              // 주문번호 (PK)
    private Long mbrNo;                // 회원번호
    private String ordStatCd;          // 주문상태코드
    private BigDecimal totOrdAmt;      // 총주문금액
    private BigDecimal totDcAmt;       // 총할인금액
    private BigDecimal totDlvyFee;     // 총배송비
    private BigDecimal finalPayAmt;    // 최종결제금액
    private LocalDateTime ordDtm;      // 주문일시

    // 시스템 컬럼
    private String sysRegId;           // 등록자
    private LocalDateTime sysRegDtm;   // 등록일시
    private String sysModId;           // 수정자
    private LocalDateTime sysModDtm;   // 수정일시

    /**
     * 주문 금액 검증
     */
    public boolean isAmountValid() {
        BigDecimal calculatedAmt = totOrdAmt.subtract(totDcAmt).add(totDlvyFee);
        return calculatedAmt.compareTo(finalPayAmt) == 0;
    }

    /**
     * 주문 취소 가능 여부
     */
    public boolean isCancellable() {
        return "10".equals(ordStatCd) || "20".equals(ordStatCd) || "30".equals(ordStatCd);
    }
}
