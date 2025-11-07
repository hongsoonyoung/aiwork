package com.api.app.entity.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 주문 배송지 Entity (OP_ORD_DLVY)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDelivery {

    private String ordNo;              // 주문번호 (PK)
    private Integer dlvySeq;           // 배송순번 (PK)
    private String rcvrNm;             // 수령인명
    private String rcvrTelNo;          // 수령인전화번호
    private String dlvyAddr;           // 배송지주소
    private String dlvyAddrDtl;        // 배송지상세주소
    private String dlvyZipCd;          // 배송지우편번호
    private String dlvyMsg;            // 배송메시지

    // 시스템 컬럼
    private String sysRegId;           // 등록자
    private LocalDateTime sysRegDtm;   // 등록일시
    private String sysModId;           // 수정자
    private LocalDateTime sysModDtm;   // 수정일시
}
