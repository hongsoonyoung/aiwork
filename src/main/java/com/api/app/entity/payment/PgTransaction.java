package com.api.app.entity.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * PG 거래 정보 Entity (OP_PG_TRX)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PgTransaction {

    private String pgTrxId;            // PG거래ID (PK)
    private Long payNo;                // 결제번호 (FK)
    private String pgCd;               // PG사코드 (10:토스, 20:이니시스, 30:나이스)
    private String pgMrchId;           // PG가맹점ID
    private BigDecimal pgTrxAmt;       // PG거래금액
    private String pgAprvNo;           // PG승인번호
    private String pgStatCd;           // PG상태코드
    private LocalDateTime pgReqDtm;    // PG요청일시
    private LocalDateTime pgResDtm;    // PG응답일시
    private String pgResMsg;           // PG응답메시지

    // 시스템 컬럼
    private String sysRegId;           // 등록자
    private LocalDateTime sysRegDtm;   // 등록일시
    private String sysModId;           // 수정자
    private LocalDateTime sysModDtm;   // 수정일시

    /**
     * 승인 완료 여부
     */
    public boolean isApproved() {
        return "10".equals(pgStatCd);
    }

    /**
     * 취소 가능 여부
     */
    public boolean isCancellable() {
        return isApproved();
    }
}
