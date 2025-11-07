package com.api.app.entity.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 주문 상세 Entity (OP_ORD_DTL)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetail {

    private String ordNo;              // 주문번호 (PK)
    private Integer ordDtlSeq;         // 주문상세순번 (PK)
    private String ordGoodsSeq;        // 주문상품순번
    private String ordProcSeq;         // 주문처리순번
    private String clmNo;              // 클레임번호
    private Long prodNo;               // 상품번호
    private String prodNm;             // 상품명
    private Integer ordQty;            // 주문수량
    private Integer cancelQty;         // 취소수량
    private Integer returnQty;         // 반품수량
    private BigDecimal ordUprc;        // 주문단가
    private BigDecimal ordAmt;         // 주문금액
    private BigDecimal dcAmt;          // 할인금액
    private BigDecimal dlvyFee;        // 배송비
    private BigDecimal payAmt;         // 결제금액
    private String ordDtlGbCd;         // 주문내역구분코드 (10:주문, 20:취소)
    private String ordDtlStatCd;       // 주문상세상태코드

    // 시스템 컬럼
    private String sysRegId;           // 등록자
    private LocalDateTime sysRegDtm;   // 등록일시
    private String sysModId;           // 수정자
    private LocalDateTime sysModDtm;   // 수정일시

    /**
     * 취소 가능 수량 계산
     */
    public int getAvailableCancelQty() {
        int usedQty = (cancelQty != null ? cancelQty : 0) + (returnQty != null ? returnQty : 0);
        return ordQty - usedQty;
    }

    /**
     * 부분 취소 가능 여부
     */
    public boolean isPartialCancellable(int requestQty) {
        return requestQty > 0 && requestQty <= getAvailableCancelQty();
    }

    /**
     * 단위 가격 계산 (할인 포함)
     */
    public BigDecimal getUnitPrice() {
        BigDecimal totalPrice = ordAmt.subtract(dcAmt != null ? dcAmt : BigDecimal.ZERO);
        return totalPrice.divide(BigDecimal.valueOf(ordQty), 2, java.math.RoundingMode.HALF_UP);
    }
}
