package com.api.app.entity.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 장바구니 Entity (OP_CART_BASE)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartBase {

    private Long cartNo;               // 장바구니번호 (PK, Sequence)
    private Long mbrNo;                // 회원번호
    private Long prodNo;               // 상품번호
    private Integer qty;               // 수량
    private String ordYn;              // 주문여부 (Y/N)
    private String useYn;              // 사용여부 (Y/N)

    // 시스템 컬럼
    private String sysRegId;           // 등록자
    private LocalDateTime sysRegDtm;   // 등록일시
    private String sysModId;           // 수정자
    private LocalDateTime sysModDtm;   // 수정일시
}
